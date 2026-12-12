package co.com.bancolombia.api.auth;

import co.com.bancolombia.api.user.UserHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;

import static org.springframework.web.reactive.function.server.RouterFunctions.route;

@Configuration
public class AuthRouterRest {

    @Bean
    public RouterFunction<ServerResponse> authRoutes(AuthHandler authHandler) {
        return route()
                .path("/api/v1/users/auth", users -> users
                        .POST("/login", authHandler::login)
                        //.POST("/refresh", authHandler::refresh)
                ).build();
    }
}
