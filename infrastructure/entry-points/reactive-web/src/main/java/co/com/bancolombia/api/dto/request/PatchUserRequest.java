package co.com.bancolombia.api.dto.request;

import java.math.BigInteger;

public record PatchUserRequest(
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
