package co.com.bancolombia.usecase.auth;

import co.com.bancolombia.model.auth.Auth;
import co.com.bancolombia.model.auth.AuthenticatedUser;
import co.com.bancolombia.model.auth.Credentials;
import co.com.bancolombia.model.auth.gateways.AuthRepository;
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
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AuthUseCaseTest {

    private AuthRepository authRepository;
    private PasswordEncoderRepository passwordEncoder;
    private UserRepository userRepository;
    private RoleRepository roleRepository;
    private AuthUseCase useCase;

    private final User user = User.builder()
            .id(BigInteger.TEN).email("ana@mail.com").password("$2a$hash").roleId(BigInteger.TWO).build();
    private final Credentials credentials = new Credentials("ana@mail.com", "Clave123");

    @BeforeEach
    void setUp() {
        authRepository = mock(AuthRepository.class);
        passwordEncoder = mock(PasswordEncoderRepository.class);
        userRepository = mock(UserRepository.class);
        roleRepository = mock(RoleRepository.class);
        useCase = new AuthUseCase(authRepository, passwordEncoder, userRepository, roleRepository);
    }

    @Test
    void loginReturnsTokenWithUserRole() {
        Auth auth = new Auth("jwt", Instant.parse("2026-12-12T13:00:00Z"));
        when(userRepository.finbdByEmail("ana@mail.com")).thenReturn(Mono.just(user));
        when(passwordEncoder.matches("Clave123", "$2a$hash")).thenReturn(Mono.just(true));
        when(roleRepository.findRoleById(BigInteger.TWO))
                .thenReturn(Mono.just(Role.builder().id(BigInteger.TWO).name(RoleName.OWNER).build()));
        when(authRepository.generateAuth(new AuthenticatedUser(BigInteger.TEN, "ana@mail.com", RoleName.OWNER)))
                .thenReturn(auth);

        assertEquals(auth, useCase.login(credentials).block());
    }

    @Test
    void loginFailsWithWrongPassword() {
        when(userRepository.finbdByEmail("ana@mail.com")).thenReturn(Mono.just(user));
        when(passwordEncoder.matches("Clave123", "$2a$hash")).thenReturn(Mono.just(false));

        BusinessException exception = assertThrows(BusinessException.class,
                () -> useCase.login(credentials).block());

        assertEquals(ExceptionCodeEnum.AUT001, exception.getCode());
        verify(authRepository, never()).generateAuth(any());
    }

    @Test
    void loginFailsWhenUserDoesNotExist() {
        when(userRepository.finbdByEmail("ana@mail.com")).thenReturn(Mono.empty());

        BusinessException exception = assertThrows(BusinessException.class,
                () -> useCase.login(credentials).block());

        assertEquals(ExceptionCodeEnum.AUT001, exception.getCode());
    }

    @Test
    void generateTokenFailsWhenRoleDoesNotExist() {
        when(roleRepository.findRoleById(BigInteger.TWO)).thenReturn(Mono.empty());

        BusinessException exception = assertThrows(BusinessException.class,
                () -> useCase.generateToken(user).block());

        assertEquals(ExceptionCodeEnum.AUT004, exception.getCode());
    }

    @Test
    void validateTokenReturnsAuthenticatedUser() {
        AuthenticatedUser authenticated = new AuthenticatedUser(BigInteger.TEN, "ana@mail.com", RoleName.CLIENT);
        when(authRepository.validateToken("jwt")).thenReturn(authenticated);

        assertEquals(authenticated, useCase.validateToken("jwt").block());
    }

    @Test
    void validateTokenPropagatesInvalidToken() {
        when(authRepository.validateToken("bad")).thenThrow(new BusinessException(ExceptionCodeEnum.AUT002));

        BusinessException exception = assertThrows(BusinessException.class,
                () -> useCase.validateToken("bad").block());

        assertEquals(ExceptionCodeEnum.AUT002, exception.getCode());
    }
}
