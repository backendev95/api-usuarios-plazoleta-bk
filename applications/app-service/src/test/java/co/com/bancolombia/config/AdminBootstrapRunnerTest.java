package co.com.bancolombia.config;

import co.com.bancolombia.model.enums.ExceptionCodeEnum;
import co.com.bancolombia.model.exceptions.BusinessException;
import co.com.bancolombia.model.user.User;
import co.com.bancolombia.usecase.auth.AdminBootstrapUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import reactor.core.publisher.Mono;

import java.lang.reflect.Field;
import java.math.BigInteger;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AdminBootstrapRunnerTest {

    private final Clock clock = Clock.fixed(Instant.parse("2026-12-12T12:00:00Z"), ZoneOffset.UTC);

    private AdminBootstrapUseCase useCase;
    private AdminBootstrapRunner runner;

    @BeforeEach
    void setUp() throws Exception {
        useCase = mock(AdminBootstrapUseCase.class);
        runner = new AdminBootstrapRunner(useCase, clock);
        // Valores que en ejecución pone @Value
        set("email", " Admin@Mail.com ");
        set("password", "Admin123");
        set("name", "Super");
        set("lastName", "Admin");
        set("document", "1090493388");
        set("phoneNumber", "+573123504549");
        set("birthDate", LocalDate.of(1995, 12, 28));
    }

    private void set(String fieldName, Object value) throws Exception {
        Field field = AdminBootstrapRunner.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(runner, value);
    }

    @Test
    void doesNothingWithoutEmail() throws Exception {
        set("email", "");

        runner.run(null);

        verify(useCase, never()).createAdmin(any());
    }

    @Test
    void doesNothingWithoutPassword() throws Exception {
        set("password", " ");

        runner.run(null);

        verify(useCase, never()).createAdmin(any());
    }

    @Test
    void createsAdminWithConfiguredData() throws Exception {
        when(useCase.createAdmin(any()))
                .thenReturn(Mono.just(User.builder().id(BigInteger.ONE).email("admin@mail.com").build()));

        runner.run(null);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(useCase).createAdmin(captor.capture());
        User admin = captor.getValue();
        assertEquals("admin@mail.com", admin.getEmail());               // normalizado
        assertEquals("Admin123", admin.getPassword());
        assertEquals("Super", admin.getName());
        assertEquals("Admin", admin.getLastName());
        assertEquals("1090493388", admin.getDocumentNumber());
        assertEquals("+573123504549", admin.getPhoneNumber());
        assertEquals(LocalDate.of(1995, 12, 28), admin.getBirthDate());
        assertEquals(LocalDate.of(2026, 12, 12), admin.getCreateAt());
    }

    @Test
    void handlesExistingAdmin() {
        when(useCase.createAdmin(any())).thenReturn(Mono.empty());

        assertDoesNotThrow(() -> runner.run(null));
    }

    @Test
    void doesNotFailTheApplicationOnError() {
        when(useCase.createAdmin(any())).thenReturn(BusinessException.error(ExceptionCodeEnum.USR005));

        assertDoesNotThrow(() -> runner.run(null));
    }
}
