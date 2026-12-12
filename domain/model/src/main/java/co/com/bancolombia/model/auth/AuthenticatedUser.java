package co.com.bancolombia.model.auth;

import java.math.BigInteger;

public record AuthenticatedUser(BigInteger id, String email, String role) {
}
