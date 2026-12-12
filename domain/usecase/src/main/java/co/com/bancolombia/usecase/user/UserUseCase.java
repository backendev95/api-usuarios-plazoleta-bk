package co.com.bancolombia.usecase.user;

import co.com.bancolombia.model.auth.gateways.PasswordEncoderRepository;
import co.com.bancolombia.model.role.gateways.RoleRepository;
import co.com.bancolombia.model.user.User;
import co.com.bancolombia.model.user.gateways.UserRepository;
import co.com.bancolombia.usecase.validations.UserValidator;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

import java.time.Clock;
import java.time.LocalDate;

@RequiredArgsConstructor
public class UserUseCase {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoderRepository passwordEncoder;
    private final UserValidator validator;
    private final Clock clock;

    public Mono<User> createUser(User user, String roleName) {
        return validator.validateCreate(user, roleName)
                .zipWhen(role -> passwordEncoder.encode(user.getPassword()))
                .map(tuple -> user.toBuilder()
                        .id(null)
                        .name(user.getName())
                        .lastName(user.getLastName())
                        .phoneNumber(user.getPhoneNumber())
                        .birthDate(user.getBirthDate())
                        .password(tuple.getT2())
                        .email(user.getEmail())
                        .documentNumber(String.valueOf(user.getDocumentNumber()))
                        .roleId(tuple.getT1().getId())
                        .createAt(LocalDate.now(clock))
                        .build())
                .flatMap(userRepository::saveUser);
    }

}
