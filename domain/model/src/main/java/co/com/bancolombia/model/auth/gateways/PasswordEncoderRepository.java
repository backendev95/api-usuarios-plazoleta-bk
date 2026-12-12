package co.com.bancolombia.model.auth.gateways;

import reactor.core.publisher.Mono;

public interface PasswordEncoderRepository {

    Mono<String> encode(String password);

    Mono<Boolean> matches(String password, String encodedPassword);
}
