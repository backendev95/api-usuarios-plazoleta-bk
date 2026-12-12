package co.com.bancolombia.passwordencoder;

import co.com.bancolombia.model.auth.gateways.PasswordEncoderRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Component
public class BCryptPasswordEncoderAdapter implements PasswordEncoderRepository {

    private final BCryptPasswordEncoder encoder =  new BCryptPasswordEncoder();

    @Override
    public Mono<String> encode(String password) {
        return Mono.fromCallable(() -> encoder.encode(password))
                .subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public Mono<Boolean> matches(String password, String encodedPassword) {
        return Mono.fromCallable(() -> encoder.matches(password, encodedPassword))
                .subscribeOn(Schedulers.boundedElastic());
    }
}
