package co.com.bancolombia.usecase.auth;

import co.com.bancolombia.model.auth.Auth;
import co.com.bancolombia.model.auth.AuthenticatedUser;
import co.com.bancolombia.model.auth.Credentials;
import co.com.bancolombia.model.auth.gateways.AuthRepository;
import co.com.bancolombia.model.auth.gateways.PasswordEncoderRepository;
import co.com.bancolombia.model.enums.ExceptionCodeEnum;
import co.com.bancolombia.model.exceptions.BusinessException;
import co.com.bancolombia.model.role.gateways.RoleRepository;
import co.com.bancolombia.model.user.User;
import co.com.bancolombia.model.user.gateways.UserRepository;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RequiredArgsConstructor
public class AuthUseCase {

    private final AuthRepository authRepository;
    private final PasswordEncoderRepository passwordEncoder;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;

    public Mono<Auth> login(Credentials credentials) {
        return userRepository.finbdByEmail(credentials.email())
                .filterWhen(userLogin -> passwordEncoder.matches(credentials.password(), userLogin.getPassword()))
                .switchIfEmpty(Mono.error(new BusinessException(ExceptionCodeEnum.AUT001)))
                .flatMap(this::generateToken);
    }

    public Mono<AuthenticatedUser> validateToken(String token) {
        return Mono.fromCallable(() -> authRepository.validateToken(token));
    }

    public Mono<Auth> generateToken(User user) {
        return roleRepository.findRoleById(user.getRoleId())
                .switchIfEmpty(Mono.error(new BusinessException(ExceptionCodeEnum.AUT004)))
                .map(role -> authRepository.generateAuth(
                        new AuthenticatedUser(user.getId(), user.getEmail(), role.getName())));
    }
}
