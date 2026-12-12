package co.com.bancolombia.api.validations;

import co.com.bancolombia.api.dto.request.CreateUserRequest;
import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RequestValidatorTest {

    private final ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
    private final RequestValidator validator = new RequestValidator(factory.getValidator());

    @AfterEach
    void close() {
        factory.close();
    }

    @Test
    void validRequestPassesThrough() {
        CreateUserRequest request = new CreateUserRequest("Ana", "Gómez", "1020304050", "+573001234567",
                LocalDate.of(1995, 4, 10), "ana@mail.com", "Clave123");

        assertSame(request, validator.validate(request).block());
    }

    @Test
    void invalidRequestFailsWithAllErrors() {
        CreateUserRequest request = new CreateUserRequest(null, null, null, null, null, null, null);

        assertThrows(RequestValidationException.class, () -> validator.validate(request).block());
    }
}
