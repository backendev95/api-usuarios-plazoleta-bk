package co.com.bancolombia.api.dto.response;

import java.math.BigInteger;

public record UserResponse(
        BigInteger id,
        String name,
        String lastName,
        String documentNumber,
        String phoneNumber,
        String email,
        String birthDate,
        BigInteger roleId
) {
}
