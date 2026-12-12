package co.com.bancolombia.api.security;

import co.com.bancolombia.model.auth.AuthenticatedUser;
import co.com.bancolombia.model.enums.ExceptionCodeEnum;
import co.com.bancolombia.model.exceptions.BusinessException;
import co.com.bancolombia.usecase.auth.AuthUseCase;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import reactor.core.publisher.Mono;
import tools.jackson.databind.json.JsonMapper;

import java.math.BigInteger;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** Pruebas unitarias del converter, el manager y el manejador de errores de seguridad. */
class SecurityComponentsTest {

    // ------------------------- JwtAuthenticationConverter -------------------------

    private final JwtAuthenticationConverter converter = new JwtAuthenticationConverter();

    private Authentication convert(String authorizationHeader) {
        MockServerHttpRequest.BaseBuilder<?> request = MockServerHttpRequest.get("/api/v1/users");
        if (authorizationHeader != null) {
            request.header(HttpHeaders.AUTHORIZATION, authorizationHeader);
        }
        return converter.convert(MockServerWebExchange.from(request)).block();
    }

    @Test
    void converterReadsBearerToken() {
        Authentication authentication = convert("Bearer abc.def.ghi");

        assertEquals("abc.def.ghi", authentication.getCredentials());
        assertEquals(false, authentication.isAuthenticated());
    }

    @Test
    void converterIgnoresMissingHeader() {
        assertNull(convert(null));
    }

    @Test
    void converterIgnoresOtherSchemes() {
        assertNull(convert("Basic dXNlcjpwYXNz"));
    }

    @Test
    void converterIgnoresEmptyToken() {
        assertNull(convert("Bearer    "));
    }

    // ------------------------- JwtAuthenticationManager -------------------------

    @Test
    void managerAuthenticatesValidTokenWithRole() {
        AuthUseCase authUseCase = mock(AuthUseCase.class);
        AuthenticatedUser user = new AuthenticatedUser(BigInteger.TEN, "ana@mail.com", "PROPIETARIO");
        when(authUseCase.validateToken("jwt")).thenReturn(Mono.just(user));

        Authentication result = new JwtAuthenticationManager(authUseCase)
                .authenticate(UsernamePasswordAuthenticationToken.unauthenticated("jwt", "jwt"))
                .block();

        assertTrue(result.isAuthenticated());
        assertEquals(user, result.getPrincipal());
        assertEquals("jwt", result.getCredentials());
        assertEquals(List.of("ROLE_PROPIETARIO"),
                result.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList());
    }

    @Test
    void managerConvertsInvalidTokenToBadCredentials() {
        AuthUseCase authUseCase = mock(AuthUseCase.class);
        when(authUseCase.validateToken("bad")).thenReturn(BusinessException.error(ExceptionCodeEnum.AUT002));

        JwtAuthenticationManager manager = new JwtAuthenticationManager(authUseCase);

        assertThrows(BadCredentialsException.class,
                () -> manager.authenticate(UsernamePasswordAuthenticationToken.unauthenticated("bad", "bad")).block());
    }

    // ------------------------- SecurityErrorHandler -------------------------

    private final SecurityErrorHandler errorHandler = new SecurityErrorHandler(JsonMapper.builder().build());

    @Test
    void commenceReturns401() {
        MockServerWebExchange exchange = MockServerWebExchange.from(MockServerHttpRequest.get("/x"));

        errorHandler.commence(exchange, new BadCredentialsException("token")).block();

        assertEquals(HttpStatus.UNAUTHORIZED, exchange.getResponse().getStatusCode());
        assertTrue(exchange.getResponse().getBodyAsString().block().contains("\"code\":\"AUT002\""));
    }

    @Test
    void accessDeniedReturns403() {
        MockServerWebExchange exchange = MockServerWebExchange.from(MockServerHttpRequest.get("/x"));

        errorHandler.handle(exchange, new AccessDeniedException("rol")).block();

        assertEquals(HttpStatus.FORBIDDEN, exchange.getResponse().getStatusCode());
        assertTrue(exchange.getResponse().getBodyAsString().block().contains("\"code\":\"AUT003\""));
    }
}
