package co.com.bancolombia.usecase.auth;

import co.com.bancolombia.model.auth.gateways.PasswordEncoderRepository;
import co.com.bancolombia.model.enums.ExceptionCodeEnum;
import co.com.bancolombia.model.exceptions.BusinessException;
import co.com.bancolombia.model.role.RoleName;
import co.com.bancolombia.model.role.gateways.RoleRepository;
import co.com.bancolombia.model.user.User;
import co.com.bancolombia.model.user.gateways.UserRepository;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

import java.time.Clock;
import java.time.LocalDate;

@RequiredArgsConstructor
public class AdminBootstrapUseCase {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoderRepository passwordEncoder;
    private final Clock clock;

    public Mono<User> createAdmin(User admin) {
        return userRepository.existsUserByEmail(admin.getEmail())
                .filter(exists -> !exists)
                .flatMap(notExists -> roleRepository.findRoleByName(RoleName.ADMIN)
                        .switchIfEmpty(BusinessException.error(ExceptionCodeEnum.USR005)))
                .zipWhen(role -> passwordEncoder.encode(admin.getPassword()))
                .map(tuple -> admin.toBuilder()
                        .id(null)
                        .roleId(tuple.getT1().getId())
                        .password(tuple.getT2())
                        .createAt(LocalDate.now(clock))
                        .build())
                .flatMap(userRepository::saveUser);
    }
}
