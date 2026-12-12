package co.com.bancolombia.api.auth.dto.response;

import java.time.Instant;

public record LoginResponse(String token, String Type, Instant expiresAt) {
}
