package co.com.bancolombia.api.security;

import co.com.bancolombia.api.auth.AuthRouterRest;
import co.com.bancolombia.model.role.RoleName;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.SecurityWebFiltersOrder;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.authentication.AuthenticationWebFilter;
import org.springframework.security.web.server.authentication.ServerAuthenticationEntryPointFailureHandler;
import org.springframework.security.web.server.context.NoOpServerSecurityContextRepository;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    public static final String LOGIN_PATH = "/api/v1/users/auth/login";
    private static final String[] PUBLIC_PATHS = {"/actuator/health/**", "/actuator/prometheus"};

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http,
                                                         JwtAuthenticationManager manager,
                                                         JwtAuthenticationConverter converter,
                                                         SecurityErrorHandler error) {

        AuthenticationWebFilter authFilter = new AuthenticationWebFilter(manager);
        authFilter.setServerAuthenticationConverter(converter);
        authFilter.setAuthenticationFailureHandler(
                new ServerAuthenticationEntryPointFailureHandler(error));

        return http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .httpBasic(ServerHttpSecurity.HttpBasicSpec::disable)
                .formLogin(ServerHttpSecurity.FormLoginSpec::disable)
                .logout(ServerHttpSecurity.LogoutSpec::disable)
                .cors(Customizer.withDefaults())
                .securityContextRepository(NoOpServerSecurityContextRepository.getInstance())
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(error)
                        .accessDeniedHandler(error))
                .authorizeExchange(auth -> auth
                        .pathMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .pathMatchers(PUBLIC_PATHS).permitAll()
                        .pathMatchers(HttpMethod.POST, LOGIN_PATH).permitAll()
                        .pathMatchers(HttpMethod.POST, "/api/v1/users/clients").permitAll()
                        .pathMatchers(HttpMethod.POST, "/api/v1/users/owners").hasRole(RoleName.ADMIN)
                        .pathMatchers(HttpMethod.POST, "/api/v1/users/employees").hasRole(RoleName.OWNER)
                        .anyExchange().authenticated())
                .addFilterAt(authFilter, SecurityWebFiltersOrder.AUTHENTICATION)
                .build();
    }
}
