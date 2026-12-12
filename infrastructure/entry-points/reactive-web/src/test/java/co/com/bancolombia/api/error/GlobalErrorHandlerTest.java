package co.com.bancolombia.api.error;

import co.com.bancolombia.model.enums.ExceptionCodeEnum;
import co.com.bancolombia.model.exceptions.BusinessException;
import co.com.bancolombia.model.exceptions.FieldError;
import co.com.bancolombia.model.exceptions.ValidationException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebInputException;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GlobalErrorHandlerTest {

    private final GlobalErrorHandler handler = new GlobalErrorHandler(JsonMapper.builder().build());

    private MockServerWebExchange exchange() {
        return MockServerWebExchange.from(MockServerHttpRequest.post("/api/v1/users/clients"));
    }

    /** Ejecuta el handler y devuelve el exchange para revisar código y cuerpo. */
    private MockServerWebExchange handle(Throwable error) {
        MockServerWebExchange exchange = exchange();
        handler.handle(exchange, error).block();
        return exchange;
    }

    private String body(MockServerWebExchange exchange) {
        return exchange.getResponse().getBodyAsString().block();
    }

    @Test
    void committedResponseIsNotRewritten() {
        MockServerWebExchange exchange = exchange();
        exchange.getResponse().setComplete().block();
        RuntimeException error = new RuntimeException("boom");

        RuntimeException thrown = assertThrows(RuntimeException.class,
                () -> handler.handle(exchange, error).block());

        assertSame(error, thrown);
    }

    @Test
    void validationExceptionReturns400WithErrors() {
        MockServerWebExchange exchange = handle(new ValidationException(List.of(
                new FieldError("email", ExceptionCodeEnum.USR007),
                new FieldError("name", ExceptionCodeEnum.USR010))));

        assertEquals(HttpStatus.BAD_REQUEST, exchange.getResponse().getStatusCode());
        String body = body(exchange);
        assertTrue(body.contains("\"code\":\"GEN001\""));
        assertTrue(body.contains("\"field\":\"email\""));
        assertTrue(body.contains("\"field\":\"name\""));
    }

    @Test
    void businessExceptionUsesItsErrorType() {
        MockServerWebExchange exchange = handle(new BusinessException(ExceptionCodeEnum.USR002, "documentNumber"));

        assertEquals(HttpStatus.CONFLICT, exchange.getResponse().getStatusCode());
        String body = body(exchange);
        assertTrue(body.contains("\"code\":\"USR002\""));
        assertTrue(body.contains("\"field\":\"documentNumber\""));
    }

    @Test
    void invalidInputReturns400() {
        MockServerWebExchange exchange = handle(new ServerWebInputException("JSON inválido"));

        assertEquals(HttpStatus.BAD_REQUEST, exchange.getResponse().getStatusCode());
        assertTrue(body(exchange).contains("\"code\":\"GEN001\""));
    }

    @Test
    void notFoundRouteHasClearMessage() {
        MockServerWebExchange exchange = handle(new ResponseStatusException(HttpStatus.NOT_FOUND));

        assertEquals(HttpStatus.NOT_FOUND, exchange.getResponse().getStatusCode());
        assertTrue(body(exchange).contains("La ruta solicitada no existe."));
    }

    @Test
    void methodNotAllowedHasClearMessage() {
        MockServerWebExchange exchange = handle(new ResponseStatusException(HttpStatus.METHOD_NOT_ALLOWED));

        assertEquals(HttpStatus.METHOD_NOT_ALLOWED, exchange.getResponse().getStatusCode());
        assertTrue(body(exchange).contains("Método HTTP no permitido para esta ruta."));
    }

    @Test
    void unsupportedMediaTypeHasClearMessage() {
        MockServerWebExchange exchange = handle(new ResponseStatusException(HttpStatus.UNSUPPORTED_MEDIA_TYPE));

        assertEquals(HttpStatus.UNSUPPORTED_MEDIA_TYPE, exchange.getResponse().getStatusCode());
        assertTrue(body(exchange).contains("Tipo de contenido no soportado. Use application/json."));
    }

    @Test
    void otherSpringStatusUsesGenericMessage() {
        MockServerWebExchange exchange = handle(new ResponseStatusException(HttpStatus.CONFLICT));

        assertEquals(HttpStatus.CONFLICT, exchange.getResponse().getStatusCode());
        assertTrue(body(exchange).contains(ExceptionCodeEnum.GEN001.getDescription()));
    }

    @Test
    void unexpectedErrorReturns500() {
        MockServerWebExchange exchange = handle(new IllegalStateException("bug"));

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, exchange.getResponse().getStatusCode());
        String body = body(exchange);
        assertTrue(body.contains("\"code\":\"GEN002\""));
        assertTrue(!body.contains("bug"));                 // el detalle interno no llega al cliente
    }
}
