package co.com.bancolombia.api.config;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsConfigurationSource;
import reactor.core.publisher.Mono;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConfigTest {

    @Test
    void corsAllowsConfiguredOriginsMethodsAndHeaders() {
        CorsConfigurationSource source = new CorsConfig().corsConfigurationSource(List.of("http://localhost:4200"));

        CorsConfiguration config = source.getCorsConfiguration(
                MockServerWebExchange.from(MockServerHttpRequest.get("/api/v1/users")));

        assertEquals(List.of("http://localhost:4200"), config.getAllowedOrigins());
        assertTrue(config.getAllowCredentials());
        assertEquals(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"), config.getAllowedMethods());
        assertEquals(List.of(HttpHeaders.AUTHORIZATION, HttpHeaders.CONTENT_TYPE), config.getAllowedHeaders());
        assertEquals(List.of(HttpHeaders.LOCATION), config.getExposedHeaders());
    }

    @Test
    void securityHeadersAreAddedToEveryResponse() {
        MockServerWebExchange exchange = MockServerWebExchange.from(MockServerHttpRequest.get("/api/v1/users"));
        exchange.getResponse().getHeaders().set("Server", "netty");

        new SecurityHeadersConfig().filter(exchange, ex -> Mono.empty()).block();

        HttpHeaders headers = exchange.getResponse().getHeaders();
        assertEquals("default-src 'self'; frame-ancestors 'self'; form-action 'self'",
                headers.getFirst("Content-Security-Policy"));
        assertEquals("max-age=31536000; includeSubDomains; preload", headers.getFirst("Strict-Transport-Security"));
        assertEquals("nosniff", headers.getFirst("X-Content-Type-Options"));
        assertEquals("no-store", headers.getFirst("Cache-Control"));
        assertEquals("no-cache", headers.getFirst("Pragma"));
        assertEquals("strict-origin-when-cross-origin", headers.getFirst("Referrer-Policy"));
        assertFalse(headers.containsHeader("Server"));
    }
}
