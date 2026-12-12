package co.com.bancolombia.api.error;

import co.com.bancolombia.api.dto.response.ErrorResponse;
import co.com.bancolombia.model.enums.ErrorTypeEnum;
import co.com.bancolombia.model.exceptions.BusinessException;
import org.springframework.http.HttpStatus;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

public final class ErrorMapper {
    private ErrorMapper() {}

    public static Mono<ServerResponse> toResponse(BusinessException exception) {
        return ServerResponse.status(toHttpStatus(exception.getCode().getType()))
                .bodyValue(ErrorResponse.of(exception));
    }

    public static HttpStatus toHttpStatus(ErrorTypeEnum type) {
        return switch (type) {
            case BAD_REQUEST -> HttpStatus.BAD_REQUEST;
            case UNAUTHORIZED -> HttpStatus.UNAUTHORIZED;
            case FORBIDDEN -> HttpStatus.FORBIDDEN;
            case NOT_FOUND -> HttpStatus.NOT_FOUND;
            case CONFLICT -> HttpStatus.CONFLICT;
            case INTERNAL -> HttpStatus.INTERNAL_SERVER_ERROR;
        };
    }
}
