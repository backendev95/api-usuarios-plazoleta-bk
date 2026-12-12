package co.com.bancolombia.api.dto.response;

import co.com.bancolombia.api.validations.FieldErrorDetail;
import co.com.bancolombia.model.enums.ExceptionCodeEnum;
import co.com.bancolombia.model.exceptions.BusinessException;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.Instant;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorResponse(
        String code,
        String message,
        String field,
        List<FieldErrorDetail> errors,
        Instant timestamp
) {
    public static ErrorResponse of(BusinessException exception) {
        return new ErrorResponse(exception.getCode().getCode(), exception.getMessage(),
                exception.getField(), null, Instant.now());
    }

    public static ErrorResponse of(ExceptionCodeEnum code) {
        return new ErrorResponse(code.getCode(), code.getDescription(), null, null, Instant.now());
    }

    public static ErrorResponse of(String code, String message) {
        return new ErrorResponse(code, message, null, null, Instant.now());
    }

    public static ErrorResponse ofValidation(List<FieldErrorDetail> errors) {
        return new ErrorResponse(ExceptionCodeEnum.GEN001.getCode(),
                ExceptionCodeEnum.GEN001.getDescription(), null, errors, Instant.now());
    }
}
