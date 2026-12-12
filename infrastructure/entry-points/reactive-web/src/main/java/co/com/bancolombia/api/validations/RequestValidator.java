package co.com.bancolombia.api.validations;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.Comparator;
import java.util.List;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class RequestValidator {

    private final Validator validator;

    public <T> Mono<T> validate(T body) {
        Set<ConstraintViolation<T>> violations = validator.validate(body);

        if (violations.isEmpty())
        {
            return Mono.just(body);
        }

        List<FieldErrorDetail> errors = violations.stream()
                .map(v -> new FieldErrorDetail(
                        v.getPropertyPath().toString(),
                        v.getMessage()))
                .sorted(Comparator.comparing(FieldErrorDetail::field))
                .toList();

        return Mono.error(new RequestValidationException(errors));
    }
}
