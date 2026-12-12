package co.com.bancolombia.api.dto.request;

import java.math.BigInteger;

public record UpdateUserRequest(
        BigInteger id,
        String name,
        String lastName,
        String documentNumber,
        String birthDate,
        String role
) {
}
