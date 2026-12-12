package co.com.bancolombia.usecase.validations;

import co.com.bancolombia.model.enums.ExceptionCodeEnum;
import co.com.bancolombia.model.exceptions.FieldError;
import co.com.bancolombia.model.exceptions.ValidationException;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class FieldValidator {

    private final List<FieldError> errors = new ArrayList<>();

    public FieldValidator required(String field, Object value) {
        boolean missing = value == null || (value instanceof String string && string.isBlank());
        if (missing) {
            add(field, ExceptionCodeEnum.USR010);
        }
        return this;
    }

    public FieldValidator maxLength(String field, String value, int max) {
        if (canCheck(field, value) && value.trim().length() > max) {
            add(field, ExceptionCodeEnum.USR011);
        }
        return  this;
    }

    public FieldValidator matches(String field, String value, Pattern pattern, ExceptionCodeEnum code) {
        if (canCheck(field, value) && !pattern.matcher(value.trim()).matches()) {
            add(field, code);
        }
        return this;
    }

    public FieldValidator isTrue(String field, boolean condition, ExceptionCodeEnum code) {
        if (!hasError(field) && !condition) {
            add(field, code);
        }
        return this;
    }

    public Mono<Void> validate() {
        return errors.isEmpty()
                ? Mono.empty()
                : Mono.error(new ValidationException(List.copyOf(errors)));
    }

    private boolean canCheck(String field, String value) {
        return value != null && !value.isBlank() && !hasError(field);
    }

    private boolean hasError(String field) {
        return errors.stream().anyMatch(error -> error.field().equals(field));
    }

    private void add(String field, ExceptionCodeEnum code) {
        errors.add(new FieldError(field, code));
    }
}
