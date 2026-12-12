package co.com.bancolombia.model.auth;
import lombok.*;

import java.time.Instant;

@Builder(toBuilder = true)
public record Auth(String token, Instant expiration) {
}
