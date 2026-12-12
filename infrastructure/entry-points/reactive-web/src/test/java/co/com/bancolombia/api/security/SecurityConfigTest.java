package co.com.bancolombia.api.security;

import co.com.bancolombia.api.auth.AuthHandler;
import co.com.bancolombia.api.auth.AuthRouterRest;
import co.com.bancolombia.api.mapper.UserDtoMapperImpl;
import co.com.bancolombia.api.user.UserHandler;
import co.com.bancolombia.api.user.UserRouterRest;
import co.com.bancolombia.model.auth.Auth;
import co.com.bancolombia.model.auth.AuthenticatedUser;
import co.com.bancolombia.model.enums.ExceptionCodeEnum;
import co.com.bancolombia.model.exceptions.BusinessException;
import co.com.bancolombia.model.role.RoleName;
import co.com.bancolombia.model.user.User;
import co.com.bancolombia.usecase.auth.AuthUseCase;
import co.com.bancolombia.usecase.user.UserUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.WebFilterChainProxy;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;
import tools.jackson.databind.json.JsonMapper;

import java.math.BigInteger;
import java.time.Instant;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** Prueba las reglas de SecurityConfig con peticiones reales contra las rutas. */
class SecurityConfigTest {

    private static final String ADMIN_TOKEN = "token-admin";
    private static final String OWNER_TOKEN = "token-owner";
    private static final String CLIENT_TOKEN = "token-client";

    private WebTestClient client;

    private final Map<String, Object> body = Map.of(
            "name", "Ana", "lastName", "Gómez", "documentNumber", "1020304050",
            "phoneNumber", "+573001234567", "birthDate", "1995-04-10",
            "email", "ana@mail.com", "password", "Clave123");

    @BeforeEach
    void setUp() {
        AuthUseCase authUseCase = mock(AuthUseCase.class);
        when(authUseCase.validateToken(ADMIN_TOKEN))
                .thenReturn(Mono.just(new AuthenticatedUser(BigInteger.ONE, "admin@mail.com", RoleName.ADMIN)));
        when(authUseCase.validateToken(OWNER_TOKEN))
                .thenReturn(Mono.just(new AuthenticatedUser(BigInteger.TWO, "owner@mail.com", RoleName.OWNER)));
        when(authUseCase.validateToken(CLIENT_TOKEN))
                .thenReturn(Mono.just(new AuthenticatedUser(BigInteger.TEN, "client@mail.com", RoleName.CLIENT)));
        when(authUseCase.validateToken("invalido"))
                .thenReturn(BusinessException.error(ExceptionCodeEnum.AUT002));
        when(authUseCase.login(any())).thenReturn(Mono.just(new Auth("jwt", Instant.now())));

        UserUseCase userUseCase = mock(UserUseCase.class);
        when(userUseCase.createUser(any(), any()))
                .thenReturn(Mono.just(User.builder().id(BigInteger.valueOf(15)).build()));

        SecurityWebFilterChain chain = new SecurityConfig().securityWebFilterChain(
                ServerHttpSecurity.http(),
                new JwtAuthenticationManager(authUseCase),
                new JwtAuthenticationConverter(),
                new SecurityErrorHandler(JsonMapper.builder().build()));

        RouterFunction<ServerResponse> routes = new UserRouterRest()
                .userRoutes(new UserHandler(userUseCase, new UserDtoMapperImpl()))
                .and(new AuthRouterRest().authRoutes(new AuthHandler(authUseCase)));

        client = WebTestClient.bindToRouterFunction(routes)
                .webFilter(new WebFilterChainProxy(chain))
                .build();
    }

    private WebTestClient.ResponseSpec post(String path, String token) {
        WebTestClient.RequestBodySpec request = client.post().uri(path).contentType(MediaType.APPLICATION_JSON);
        if (token != null) {
            request.header(HttpHeaders.AUTHORIZATION, "Bearer " + token);
        }
        return request.bodyValue(body).exchange();
    }

    @Test
    void clientRegistrationIsPublic() {
        post("/api/v1/users/clients", null).expectStatus().isCreated();
    }

    @Test
    void loginIsPublic() {
        post(SecurityConfig.LOGIN_PATH, null).expectStatus().isOk();
    }

    @Test
    void createOwnerWithoutTokenReturns401() {
        post("/api/v1/users/owners", null)
                .expectStatus().isUnauthorized()
                .expectBody().jsonPath("$.code").isEqualTo("AUT002");
    }

    @Test
    void createOwnerWithInvalidTokenReturns401() {
        post("/api/v1/users/owners", "invalido").expectStatus().isUnauthorized();
    }

    @Test
    void createOwnerAsClientReturns403() {
        post("/api/v1/users/owners", CLIENT_TOKEN)
                .expectStatus().isForbidden()
                .expectBody().jsonPath("$.code").isEqualTo("AUT003");
    }

    @Test
    void createOwnerAsAdminIsAllowed() {
        post("/api/v1/users/owners", ADMIN_TOKEN).expectStatus().isCreated();
    }

    @Test
    void createEmployeeAsOwnerIsAllowed() {
        post("/api/v1/users/employees", OWNER_TOKEN).expectStatus().isCreated();
    }

    @Test
    void createEmployeeAsAdminReturns403() {
        post("/api/v1/users/employees", ADMIN_TOKEN).expectStatus().isForbidden();
    }

    @Test
    void otherRoutesRequireAuthentication() {
        client.get().uri("/api/v1/users/15").exchange().expectStatus().isUnauthorized();
    }
}
