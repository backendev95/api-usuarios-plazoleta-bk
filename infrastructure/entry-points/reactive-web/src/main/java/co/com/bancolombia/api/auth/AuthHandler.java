package co.com.bancolombia.api.auth;

import co.com.bancolombia.api.auth.dto.request.LoginRequest;
import co.com.bancolombia.api.auth.dto.response.LoginResponse;
import co.com.bancolombia.model.auth.Credentials;
import co.com.bancolombia.model.enums.ExceptionCodeEnum;
import co.com.bancolombia.model.exceptions.BusinessException;
import co.com.bancolombia.usecase.auth.AuthUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class AuthHandler {

    private static final String TOKEN_TYPE = "Bearer";

    private final AuthUseCase authUseCase;

    public Mono<ServerResponse> login(ServerRequest request) {
        return request.bodyToMono(LoginRequest.class)
                .filter(this::isValid)
                .switchIfEmpty(BusinessException.error(ExceptionCodeEnum.AUT005))
                .map(body -> new Credentials(body.email().trim().toLowerCase(), body.password()))
                .flatMap(authUseCase::login)
                .flatMap(auth -> ServerResponse.ok()
                        .bodyValue(new LoginResponse(auth.token(), TOKEN_TYPE, auth.expiration())));
    }

    private boolean isValid(LoginRequest body) {
        return body.email() != null && !body.email().isBlank()
                && body.password() != null && !body.password().isBlank();
    }
}
