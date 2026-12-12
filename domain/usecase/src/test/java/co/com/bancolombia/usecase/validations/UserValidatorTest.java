package co.com.bancolombia.usecase.validations;

import co.com.bancolombia.model.enums.ExceptionCodeEnum;
import co.com.bancolombia.model.exceptions.BusinessException;
import co.com.bancolombia.model.exceptions.FieldError;
import co.com.bancolombia.model.exceptions.ValidationException;
import co.com.bancolombia.model.role.Role;
import co.com.bancolombia.model.role.RoleName;
import co.com.bancolombia.model.role.gateways.RoleRepository;
import co.com.bancolombia.model.user.User;
import co.com.bancolombia.model.user.gateways.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Mono;

import java.math.BigInteger;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class UserValidatorTest {

    /** "Hoy" fijo: 12 de diciembre de 2026. */
    private final Clock clock = Clock.fixed(Instant.parse("2026-12-12T12:00:00Z"), ZoneOffset.UTC);

    private UserRepository userRepository;
    private RoleRepository roleRepository;
    private UserValidator validator;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        roleRepository = mock(RoleRepository.class);
        validator = new UserValidator(userRepository, roleRepository, clock);

        // Por defecto: documento y correo libres, y todos los roles existen.
        // Se configuran siempre porque validateCreate arma la cadena completa al llamarse.
        when(userRepository.existsUserByDocumentNumber(any())).thenReturn(Mono.just(false));
        when(userRepository.existsUserByEmail(any())).thenReturn(Mono.just(false));
        when(roleRepository.findRoleByName(any()))
                .thenAnswer(inv -> Mono.just(Role.builder().id(BigInteger.TWO).name(inv.getArgument(0)).build()));
    }

    private User validUser() {
        return User.builder()
                .name("Ana")
                .lastName("Gómez")
                .documentNumber("1020304050")
                .phoneNumber("+573001234567")
                .email("ana@mail.com")
                .password("Clave123")
                .birthDate(LocalDate.of(1995, 4, 10))
                .build();
    }

    private Map<String, ExceptionCodeEnum> fieldErrors(User user, String role) {
        ValidationException exception = assertThrows(ValidationException.class,
                () -> validator.validateCreate(user, role).block());
        return exception.getErrors().stream()
                .collect(Collectors.toMap(FieldError::field, FieldError::code));
    }

    // ------------------------- casos válidos -------------------------

    @Test
    void validClientReturnsRole() {
        Role role = validator.validateCreate(validUser(), RoleName.CLIENT).block();

        assertEquals(RoleName.CLIENT, role.getName());
    }

    @Test
    void adultEmployeeIsValid() {
        Role role = validator.validateCreate(validUser(), RoleName.EMPLOYEE).block();

        assertEquals(RoleName.EMPLOYEE, role.getName());
    }

    @Test
    void underageClientIsValid() {
        User minor = validUser().toBuilder().birthDate(LocalDate.of(2015, 1, 1)).build();

        Role role = validator.validateCreate(minor, RoleName.CLIENT).block();

        assertEquals(RoleName.CLIENT, role.getName());
    }

    // ------------------------- validación de campos -------------------------

    @Test
    void emptyUserReportsAllRequiredFields() {
        Map<String, ExceptionCodeEnum> errors = fieldErrors(new User(), RoleName.OWNER);

        assertEquals(Map.of(
                "name", ExceptionCodeEnum.USR010,
                "lastName", ExceptionCodeEnum.USR010,
                "documentNumber", ExceptionCodeEnum.USR010,
                "phoneNumber", ExceptionCodeEnum.USR010,
                "email", ExceptionCodeEnum.USR010,
                "password", ExceptionCodeEnum.USR010,
                "birthDate", ExceptionCodeEnum.USR010), errors);
    }

    @Test
    void invalidFormatsAreReported() {
        User user = validUser().toBuilder()
                .name("a".repeat(101))
                .lastName("b".repeat(101))
                .documentNumber("12a")
                .phoneNumber("abc")
                .email("a".repeat(151) + "@mail.com")
                .password("123")
                .birthDate(LocalDate.of(2030, 1, 1))
                .build();

        Map<String, ExceptionCodeEnum> errors = fieldErrors(user, RoleName.OWNER);

        assertEquals(Map.of(
                "name", ExceptionCodeEnum.USR011,
                "lastName", ExceptionCodeEnum.USR011,
                "documentNumber", ExceptionCodeEnum.USR009,
                "phoneNumber", ExceptionCodeEnum.USR008,
                "email", ExceptionCodeEnum.USR011,
                "password", ExceptionCodeEnum.USR013,
                "birthDate", ExceptionCodeEnum.USR012), errors);
    }

    @Test
    void invalidEmailFormatIsReported() {
        User user = validUser().toBuilder().email("sin-arroba").build();

        assertEquals(Map.of("email", ExceptionCodeEnum.USR007), fieldErrors(user, RoleName.CLIENT));
    }

    @Test
    void underageOwnerIsRejected() {
        User minor = validUser().toBuilder().birthDate(LocalDate.of(2015, 1, 1)).build();

        assertEquals(Map.of("birthDate", ExceptionCodeEnum.USR004), fieldErrors(minor, RoleName.OWNER));
    }

    @Test
    void underageEmployeeIsRejected() {
        User minor = validUser().toBuilder().birthDate(LocalDate.of(2015, 1, 1)).build();

        assertEquals(Map.of("birthDate", ExceptionCodeEnum.USR004), fieldErrors(minor, RoleName.EMPLOYEE));
    }

    // ------------------------- reglas con base de datos -------------------------

    @Test
    void duplicatedDocumentIsRejected() {
        when(userRepository.existsUserByDocumentNumber("1020304050")).thenReturn(Mono.just(true));

        BusinessException exception = assertThrows(BusinessException.class,
                () -> validator.validateCreate(validUser(), RoleName.CLIENT).block());

        assertEquals(ExceptionCodeEnum.USR002, exception.getCode());
    }

    @Test
    void duplicatedEmailIsRejected() {
        when(userRepository.existsUserByEmail("ana@mail.com")).thenReturn(Mono.just(true));

        BusinessException exception = assertThrows(BusinessException.class,
                () -> validator.validateCreate(validUser(), RoleName.CLIENT).block());

        assertEquals(ExceptionCodeEnum.USR003, exception.getCode());
    }

    @Test
    void missingRoleIsRejected() {
        when(roleRepository.findRoleByName(RoleName.CLIENT)).thenReturn(Mono.empty());

        BusinessException exception = assertThrows(BusinessException.class,
                () -> validator.validateCreate(validUser(), RoleName.CLIENT).block());

        assertEquals(ExceptionCodeEnum.USR005, exception.getCode());
    }

    @Test
    void validationErrorStopsBeforeDatabaseRules() {
        when(userRepository.existsUserByDocumentNumber(any())).thenReturn(Mono.just(true));

        ValidationException exception = assertThrows(ValidationException.class,
                () -> validator.validateCreate(new User(), RoleName.CLIENT).block());

        assertEquals(7, exception.getErrors().size());
        assertEquals(List.of("name", "lastName", "documentNumber", "phoneNumber", "email", "password", "birthDate"),
                exception.getErrors().stream().map(FieldError::field).toList());
    }
}
