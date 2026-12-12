package co.com.bancolombia.usecase.user;

import co.com.bancolombia.model.auth.gateways.PasswordEncoderRepository;
import co.com.bancolombia.model.enums.ExceptionCodeEnum;
import co.com.bancolombia.model.exceptions.BusinessException;
import co.com.bancolombia.model.role.Role;
import co.com.bancolombia.model.role.RoleName;
import co.com.bancolombia.model.role.gateways.RoleRepository;
import co.com.bancolombia.model.user.User;
import co.com.bancolombia.model.user.gateways.UserRepository;
import co.com.bancolombia.usecase.validations.UserValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Mono;

import java.math.BigInteger;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UserUseCaseTest {

    private final Clock clock = Clock.fixed(Instant.parse("2026-12-12T12:00:00Z"), ZoneOffset.UTC);

    private UserRepository userRepository;
    private PasswordEncoderRepository passwordEncoder;
    private UserValidator validator;
    private UserUseCase useCase;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        passwordEncoder = mock(PasswordEncoderRepository.class);
        validator = mock(UserValidator.class);
        useCase = new UserUseCase(userRepository, mock(RoleRepository.class), passwordEncoder, validator, clock);
    }

    private User input() {
        return User.builder()
                .id(BigInteger.valueOf(99))
                .name("Ana")
                .lastName("Gómez")
                .documentNumber("1020304050")
                .phoneNumber("+573001234567")
                .email("ana@mail.com")
                .password("Clave123")
                .birthDate(LocalDate.of(1995, 4, 10))
                .build();
    }

    @Test
    void createUserSavesEncodedPasswordRoleAndDate() {
        User user = input();
        when(validator.validateCreate(user, RoleName.OWNER))
                .thenReturn(Mono.just(Role.builder().id(BigInteger.TWO).name(RoleName.OWNER).build()));
        when(passwordEncoder.encode("Clave123")).thenReturn(Mono.just("$2a$hash"));
        when(userRepository.saveUser(any())).thenAnswer(inv -> Mono.just(inv.getArgument(0)));

        User saved = useCase.createUser(user, RoleName.OWNER).block();

        assertNull(saved.getId());                                  // nunca se acepta el id del cliente
        assertEquals("$2a$hash", saved.getPassword());             // clave cifrada
        assertEquals(BigInteger.TWO, saved.getRoleId());
        assertEquals(LocalDate.of(2026, 12, 12), saved.getCreateAt());
        assertEquals("Ana", saved.getName());
        assertEquals("Gómez", saved.getLastName());
        assertEquals("1020304050", saved.getDocumentNumber());
        assertEquals("+573001234567", saved.getPhoneNumber());
        assertEquals("ana@mail.com", saved.getEmail());
        assertEquals(LocalDate.of(1995, 4, 10), saved.getBirthDate());
    }

    @Test
    void createUserStopsWhenValidationFails() {
        User user = input();
        when(validator.validateCreate(user, RoleName.CLIENT))
                .thenReturn(BusinessException.error(ExceptionCodeEnum.USR002));

        BusinessException exception = assertThrows(BusinessException.class,
                () -> useCase.createUser(user, RoleName.CLIENT).block());

        assertEquals(ExceptionCodeEnum.USR002, exception.getCode());
        verify(passwordEncoder, never()).encode(any());
        verify(userRepository, never()).saveUser(any());
    }
}
