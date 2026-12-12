package co.com.bancolombia.api.validations;

import java.util.List;

public class RequestValidationException extends RuntimeException {

    private final List<FieldErrorDetail> errors;

    public RequestValidationException(List<FieldErrorDetail> errors) {
        super("La petición tiene campos inválidos.");
        this.errors = errors;
    }
}
