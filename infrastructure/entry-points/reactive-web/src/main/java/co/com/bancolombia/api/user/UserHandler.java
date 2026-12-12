package co.com.bancolombia.api.user;

import co.com.bancolombia.api.dto.request.CreateUserRequest;
import co.com.bancolombia.api.mapper.UserDtoMapper;
import co.com.bancolombia.api.validations.RequestValidator;
import co.com.bancolombia.model.auth.AuthenticatedUser;
import co.com.bancolombia.model.auth.Requester;
import co.com.bancolombia.model.role.RoleName;
import co.com.bancolombia.usecase.user.UserUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import org.springframework.web.server.ServerWebInputException;
import reactor.core.publisher.Mono;

import java.net.URI;

@Component
@RequiredArgsConstructor
public class UserHandler {

    private final UserUseCase userUseCase;
    private final UserDtoMapper userDtoMapper;

    public Mono<ServerResponse> createOwner(ServerRequest request) {
        return createUser(request, RoleName.OWNER);
    }

    public Mono<ServerResponse> createEmployee(ServerRequest request) {
        return createUser(request, RoleName.EMPLOYEE);
    }

    public Mono<ServerResponse> createClient(ServerRequest request) {
        return createUser(request, RoleName.CLIENT);
    }

    private Mono<ServerResponse> createUser(ServerRequest request, String roleName) {
        return request.bodyToMono(CreateUserRequest.class)
                .switchIfEmpty(Mono.error(new ServerWebInputException("El body es obligatorio.")))
                .map(userDtoMapper::toModel)
                .flatMap(user -> userUseCase.createUser(user, roleName))
                .flatMap(user -> ServerResponse
                        .created(URI.create("/api/v1/users/" + user.getId()))
                        .bodyValue(userDtoMapper.toResponse(user)));
    }

    private Mono<Requester> currentRequester(ServerRequest request) {
        return request.principal()
                .cast(Authentication.class)
                .map(auth -> (AuthenticatedUser) auth.getPrincipal())
                .map(user -> new Requester(user.id(), user.role()));
    }

}
