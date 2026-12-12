package co.com.bancolombia.api.auth;

import co.com.bancolombia.api.error.GlobalErrorHandler;
import co.com.bancolombia.model.auth.Auth;
import co.com.bancolombia.model.auth.Credentials;
import co.com.bancolombia.model.enums.ExceptionCodeEnum;
import co.com.bancolombia.model.exceptions.BusinessException;
import co.com.bancolombia.usecase.auth.AuthUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.web.reactive.function.server.HandlerStrategies;
import reactor.core.publisher.Mono;
import tools.jackson.databind.json.JsonMapper;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AuthRouterRestTest {

    private static final String LOGIN = "/api/v1/users/auth/login";

    private AuthUseCase authUseCase;
    private WebTestClient client;

    @BeforeEach
    void setUp() {
        authUseCase = mock(AuthUseCase.class);
        client = WebTestClient
                .bindToRouterFunction(new AuthRouterRest().authRoutes(new AuthHandler(authUseCase)))
                .handlerStrategies(HandlerStrategies.builder()
                        .exceptionHandler(new GlobalErrorHandler(JsonMapper.builder().build()))
                        .build())
                .build();
    }

    private WebTestClient.ResponseSpec login(String email, String password) {
        Map<String, String> body = new HashMap<>();   // HashMap admite valores null
        body.put("email", email);
        body.put("password", password);
        return client.post().uri(LOGIN)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(body)
                .exchange();
    }

    private void expectMissingCredentials(WebTestClient.ResponseSpec response) {
        response.expectStatus().isBadRequest()
                .expectBody().jsonPath("$.code").isEqualTo("AUT005");
        verify(authUseCase, never()).login(any());
    }

    @Test
    void validLoginReturnsToken() {
        when(authUseCase.login(new Credentials("ana@mail.com", "Clave123")))
                .thenReturn(Mono.just(new Auth("jwt-firmado", Instant.parse("2026-12-12T13:00:00Z"))));

        login("  Ana@Mail.com ", "Clave123")                     // se normaliza: trim + minúsculas
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.token").isEqualTo("jwt-firmado")
                .jsonPath("$.Type").isEqualTo("Bearer")
                .jsonPath("$.expiresAt").exists();
    }

    @Test
    void wrongCredentialsReturn401() {
        when(authUseCase.login(any())).thenReturn(BusinessException.error(ExceptionCodeEnum.AUT001));

        login("ana@mail.com", "mala123")
                .expectStatus().isUnauthorized()
                .expectBody().jsonPath("$.code").isEqualTo("AUT001");
    }

    @Test
    void nullEmailIsRejected() {
        expectMissingCredentials(login(null, "Clave123"));
    }

    @Test
    void blankEmailIsRejected() {
        expectMissingCredentials(login("  ", "Clave123"));
    }

    @Test
    void nullPasswordIsRejected() {
        expectMissingCredentials(login("ana@mail.com", null));
    }

    @Test
    void blankPasswordIsRejected() {
        expectMissingCredentials(login("ana@mail.com", " "));
    }

    @Test
    void emptyBodyIsRejected() {
        expectMissingCredentials(client.post().uri(LOGIN)
                .contentType(MediaType.APPLICATION_JSON)
                .exchange());
    }
}
