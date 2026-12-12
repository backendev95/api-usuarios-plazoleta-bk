package co.com.bancolombia.model.exceptions;

import co.com.bancolombia.model.enums.ExceptionCodeEnum;

public record FieldError(String field, ExceptionCodeEnum code) {
    public String message() {
        return code.getDescription();
    }
}
