package co.com.bancolombia.usecase.auth;

import co.com.bancolombia.model.auth.gateways.PasswordEncoderRepository;
import co.com.bancolombia.model.enums.ExceptionCodeEnum;
import co.com.bancolombia.model.exceptions.BusinessException;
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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AdminBootstrapUseCaseTest {

    private final Clock clock = Clock.fixed(Instant.parse("2026-12-12T12:00:00Z"), ZoneOffset.UTC);

    private UserRepository userRepository;
    private RoleRepository roleRepository;
    private PasswordEncoderRepository passwordEncoder;
    private AdminBootstrapUseCase useCase;

    private final User admin = User.builder()
            .id(BigInteger.valueOf(50)).email("admin@mail.com").password("Admin123").build();

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        roleRepository = mock(RoleRepository.class);
        passwordEncoder = mock(PasswordEncoderRepository.class);
        useCase = new AdminBootstrapUseCase(userRepository, roleRepository, passwordEncoder, clock);
    }

    @Test
    void createsAdminWhenItDoesNotExist() {
        when(userRepository.existsUserByEmail("admin@mail.com")).thenReturn(Mono.just(false));
        when(roleRepository.findRoleByName(RoleName.ADMIN))
                .thenReturn(Mono.just(Role.builder().id(BigInteger.ONE).name(RoleName.ADMIN).build()));
        when(passwordEncoder.encode("Admin123")).thenReturn(Mono.just("$2a$hash"));
        when(userRepository.saveUser(any())).thenAnswer(inv -> Mono.just(inv.getArgument(0)));

        User saved = useCase.createAdmin(admin).block();

        assertNull(saved.getId());
        assertEquals(BigInteger.ONE, saved.getRoleId());
        assertEquals("$2a$hash", saved.getPassword());
        assertEquals(LocalDate.of(2026, 12, 12), saved.getCreateAt());
    }

    @Test
    void doesNothingWhenAdminAlreadyExists() {
        when(userRepository.existsUserByEmail("admin@mail.com")).thenReturn(Mono.just(true));

        assertNull(useCase.createAdmin(admin).block());
        verify(userRepository, never()).saveUser(any());
    }

    @Test
    void failsWhenAdminRoleDoesNotExist() {
        when(userRepository.existsUserByEmail("admin@mail.com")).thenReturn(Mono.just(false));
        when(roleRepository.findRoleByName(RoleName.ADMIN)).thenReturn(Mono.empty());

        BusinessException exception = assertThrows(BusinessException.class,
                () -> useCase.createAdmin(admin).block());

        assertEquals(ExceptionCodeEnum.USR005, exception.getCode());
    }
}
