package co.com.bancolombia.api.error;

import co.com.bancolombia.api.dto.response.ErrorResponse;
import co.com.bancolombia.api.validations.FieldErrorDetail;
import co.com.bancolombia.model.enums.ExceptionCodeEnum;
import co.com.bancolombia.model.exceptions.BusinessException;
import co.com.bancolombia.model.exceptions.ValidationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.ServerWebInputException;
import org.springframework.web.server.WebExceptionHandler;
import reactor.core.publisher.Mono;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

/**
 * Convierte cualquier excepción en una respuesta JSON con el código HTTP adecuado.
 * Los if van de lo más específico a lo más general: la primera coincidencia gana.
 */
@Slf4j
@Component
@Order(-2)                       // antes del manejador por defecto de Spring Boot (-1)
@RequiredArgsConstructor
public class GlobalErrorHandler implements WebExceptionHandler {

    private final ObjectMapper objectMapper;

    @Override
    public Mono<Void> handle(ServerWebExchange exchange, Throwable ex) {

        // 0. Si ya se empezó a enviar la respuesta, no se puede escribir otra encima
        if (exchange.getResponse().isCommitted()) {
            return Mono.error(ex);
        }

        // 1. Varios campos inválidos (dominio) → 400 con la lista.
        //    Debe ir ANTES de BusinessException porque ValidationException hereda de ella.
        if (ex instanceof ValidationException validationException) {
            List<FieldErrorDetail> errors = validationException.getErrors().stream()
                    .map(error -> new FieldErrorDetail(error.field(), error.message()))
                    .toList();
            return write(exchange, HttpStatus.BAD_REQUEST, ErrorResponse.ofValidation(errors));
        }

        // 2. Una regla de negocio (USR001, USR002...) → el código HTTP que diga su ErrorType
        if (ex instanceof BusinessException businessException) {
            return write(exchange,
                    ErrorMapper.toHttpStatus(businessException.getCode().getType()),
                    ErrorResponse.of(businessException));
        }

        // 3. JSON mal formado, tipo incorrecto o fecha ilegible ("dateOfBirth": "ayer") → 400.
        //    Debe ir ANTES de ResponseStatusException porque hereda de ella.
        if (ex instanceof ServerWebInputException) {
            log.debug("Petición inválida en {}: {}", exchange.getRequest().getPath(), ex.getMessage());
            return write(exchange, HttpStatus.BAD_REQUEST, ErrorResponse.of(ExceptionCodeEnum.GEN001));
        }

        // 4. Otros errores de Spring con código: ruta inexistente (404), método no permitido (405)...
        if (ex instanceof ResponseStatusException responseStatusException) {
            HttpStatusCode status = responseStatusException.getStatusCode();
            return write(exchange, status,
                    ErrorResponse.of(ExceptionCodeEnum.GEN001.getCode(), messageFor(status)));
        }

        // 5. Cualquier otra cosa es un error del código → 500.
        //    El detalle va al log; al cliente solo un mensaje genérico.
        log.error("Error no controlado en {}", exchange.getRequest().getPath(), ex);
        return write(exchange, HttpStatus.INTERNAL_SERVER_ERROR,
                ErrorResponse.of(ExceptionCodeEnum.GEN002));
    }

    /** Mensaje claro para los errores de Spring más comunes. */
    private String messageFor(HttpStatusCode status) {
        return switch (status.value()) {
            case 404 -> "La ruta solicitada no existe.";
            case 405 -> "Método HTTP no permitido para esta ruta.";
            case 415 -> "Tipo de contenido no soportado. Use application/json.";
            default -> ExceptionCodeEnum.GEN001.getDescription();
        };
    }

    /** Escribe el ErrorResponse como JSON en la respuesta. */
    private Mono<Void> write(ServerWebExchange exchange, HttpStatusCode status, ErrorResponse body) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(status);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        return Mono.fromCallable(() -> objectMapper.writeValueAsBytes(body))   // objeto → bytes JSON
                .map(bytes -> response.bufferFactory().wrap(bytes))           // bytes → buffer de Netty
                .flatMap(buffer -> response.writeWith(Mono.just(buffer)));     // envía la respuesta
    }
}