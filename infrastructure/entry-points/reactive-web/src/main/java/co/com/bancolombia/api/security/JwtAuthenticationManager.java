package co.com.bancolombia.api.security;

import co.com.bancolombia.model.exceptions.BusinessException;
import co.com.bancolombia.usecase.auth.AuthUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.ReactiveAuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.List;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationManager implements ReactiveAuthenticationManager {
    private static final String ROLE_PREFIX = "ROLE_";

    private final AuthUseCase authUseCase;


    @Override
    public Mono<Authentication> authenticate(Authentication authentication) {

        String token = String.valueOf(authentication.getCredentials());

        return authUseCase.validateToken(token)
                .<Authentication>map(user -> UsernamePasswordAuthenticationToken.authenticated(
                        user,
                        token,
                        List.of(new SimpleGrantedAuthority(ROLE_PREFIX + user.role()))))
                .onErrorMap(BusinessException.class,
                        e -> new BadCredentialsException(e.getMessage(), e));
    }
}
