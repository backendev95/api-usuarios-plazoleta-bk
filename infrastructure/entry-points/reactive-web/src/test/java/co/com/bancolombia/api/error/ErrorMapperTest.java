package co.com.bancolombia.api.error;

import co.com.bancolombia.model.enums.ErrorTypeEnum;
import co.com.bancolombia.model.enums.ExceptionCodeEnum;
import co.com.bancolombia.model.exceptions.BusinessException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.reactive.function.server.ServerResponse;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ErrorMapperTest {

    @Test
    void everyErrorTypeHasItsHttpStatus() {
        Map<ErrorTypeEnum, HttpStatus> expected = Map.of(
                ErrorTypeEnum.BAD_REQUEST, HttpStatus.BAD_REQUEST,
                ErrorTypeEnum.UNAUTHORIZED, HttpStatus.UNAUTHORIZED,
                ErrorTypeEnum.FORBIDDEN, HttpStatus.FORBIDDEN,
                ErrorTypeEnum.NOT_FOUND, HttpStatus.NOT_FOUND,
                ErrorTypeEnum.CONFLICT, HttpStatus.CONFLICT,
                ErrorTypeEnum.INTERNAL, HttpStatus.INTERNAL_SERVER_ERROR);

        for (ErrorTypeEnum type : ErrorTypeEnum.values()) {
            assertEquals(expected.get(type), ErrorMapper.toHttpStatus(type), type.name());
        }
    }

    @Test
    void toResponseUsesExceptionStatus() {
        ServerResponse response = ErrorMapper.toResponse(new BusinessException(ExceptionCodeEnum.USR001)).block();

        assertEquals(HttpStatus.NOT_FOUND, response.statusCode());
    }
}
