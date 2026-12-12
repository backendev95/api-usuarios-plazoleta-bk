package co.com.bancolombia.usecase.validations;

import co.com.bancolombia.model.auth.Requester;
import co.com.bancolombia.model.auth.gateways.PasswordEncoderRepository;
import co.com.bancolombia.model.enums.ExceptionCodeEnum;
import co.com.bancolombia.model.exceptions.BusinessException;
import co.com.bancolombia.model.role.Role;
import co.com.bancolombia.model.role.RoleName;
import co.com.bancolombia.model.role.gateways.RoleRepository;
import co.com.bancolombia.model.user.User;
import co.com.bancolombia.model.user.gateways.UserRepository;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

import java.math.BigInteger;
import java.time.Clock;
import java.time.LocalDate;
import java.time.Period;
import java.util.regex.Pattern;

@RequiredArgsConstructor
public class UserValidator {

    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+\\.[\\w.]+$");
    private static final Pattern PHONE = Pattern.compile("^\\+?\\d{1,12}$");
    private static final Pattern DOCUMENT = Pattern.compile("^\\d{5,20}$");
    private static final Pattern PASSWORD = Pattern.compile("^(?=.*[A-Za-z])(?=.*\\d).{8,64}$");

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final Clock clock;

    public Mono<Role> validateCreate(User user, String roleName) {
        return validateFields(user, roleName)
                .then(validateDocumentNotExists(user.getDocumentNumber()))
                .then(validateEmailNotExists(user.getEmail()))
                .then(findRole(roleName));
    }

    private Mono<Void> validateFields(User user, String roleName) {
        return Mono.defer(() -> new FieldValidator()
                .required("name", user.getName())
                .maxLength("name", user.getName(), 100)

                .required("lastName", user.getLastName())
                .maxLength("lastName", user.getLastName(), 100)

                .required("documentNumber", user.getDocumentNumber())
                .matches("documentNumber", user.getDocumentNumber(), DOCUMENT, ExceptionCodeEnum.USR009)

                .required("phoneNumber", user.getPhoneNumber())
                .matches("phoneNumber", user.getPhoneNumber(), PHONE, ExceptionCodeEnum.USR008)

                .required("email", user.getEmail())
                .maxLength("email", user.getEmail(), 150)
                .matches("email", user.getEmail(), EMAIL, ExceptionCodeEnum.USR007)

                .required("password", user.getPassword())
                .matches("password", user.getPassword(), PASSWORD, ExceptionCodeEnum.USR013)

                .required("birthDate", user.getBirthDate())
                .isTrue("birthDate", isInThePast(user.getBirthDate()), ExceptionCodeEnum.USR012)
                .isTrue("birthDate", !requiresAdult(roleName) || isOfLegalAge(user.getBirthDate()),
                        ExceptionCodeEnum.USR004)

                .validate());
    }

    private Mono<Void> validateLegalAge(LocalDate birtDate, String roleName) {
        return Mono.fromRunnable(() -> {
            boolean requiresAdult = RoleName.OWNER.equals(roleName) || RoleName.EMPLOYEE.equals(roleName);
            if (requiresAdult && !isOfLegalAge(birtDate)) {
                throw new BusinessException(ExceptionCodeEnum.USR004);
            }
        });
    }

    private boolean isInThePast(LocalDate date) {
        return date == null || date.isBefore(LocalDate.now(clock));   // null ya lo reporta required
    }

    private boolean requiresAdult(String roleName) {
        return RoleName.OWNER.equals(roleName) || RoleName.EMPLOYEE.equals(roleName);
    }

    private boolean isOfLegalAge(LocalDate birthDate) {
        return birthDate == null
                || Period.between(birthDate, LocalDate.now(clock)).getYears() >= 18;
    }

    private Mono<Void> validateDocumentNotExists(String documentNumber) {
        return userRepository.existsUserByDocumentNumber(documentNumber)
                .filter(exists -> !exists)
                .switchIfEmpty(BusinessException.error(ExceptionCodeEnum.USR002))
                .then();
    }

    private Mono<Void> validateEmailNotExists(String email) {
        return userRepository.existsUserByEmail(email)
                .filter(exists -> !exists)
                .switchIfEmpty(BusinessException.error(ExceptionCodeEnum.USR003))
                .then();
    }

    private Mono<Role> findRole(String roleName) {
        return roleRepository.findRoleByName(roleName)
                .switchIfEmpty(BusinessException.error(ExceptionCodeEnum.USR005));
    }
}
