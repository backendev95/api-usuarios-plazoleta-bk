package co.com.bancolombia.api.dto.request;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record CreateUserRequest(

        String name,
        String lastName,
        String documentNumber,
        String phoneNumber,
        LocalDate birthDate,
        String email,
        String password
) {
    @Override
    public String toString() {
        return "CreateUserRequest{" +
                "email='" + email + '}';
    }
}
