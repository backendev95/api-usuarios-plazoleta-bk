package co.com.bancolombia.api;

import co.com.bancolombia.api.error.GlobalErrorHandler;
import co.com.bancolombia.api.mapper.UserDtoMapperImpl;
import co.com.bancolombia.api.user.UserHandler;
import co.com.bancolombia.api.user.UserRouterRest;
import co.com.bancolombia.model.enums.ExceptionCodeEnum;
import co.com.bancolombia.model.exceptions.FieldError;
import co.com.bancolombia.model.exceptions.ValidationException;
import co.com.bancolombia.model.role.RoleName;
import co.com.bancolombia.model.user.User;
import co.com.bancolombia.usecase.user.UserUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.web.reactive.function.server.HandlerStrategies;
import reactor.core.publisher.Mono;
import tools.jackson.databind.json.JsonMapper;

import java.math.BigInteger;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Prueba UserRouterRest + UserHandler sin levantar Spring ni la seguridad. */
class UserRouterRestTest {

    private UserUseCase userUseCase;
    private WebTestClient client;

    private final Map<String, Object> body = Map.of(
            "name", "Ana",
            "lastName", "Gómez",
            "documentNumber", "1020304050",
            "phoneNumber", "+573001234567",
            "birthDate", "1995-04-10",
            "email", "ana@mail.com",
            "password", "Clave123");

    @BeforeEach
    void setUp() {
        userUseCase = mock(UserUseCase.class);
        UserHandler handler = new UserHandler(userUseCase, new UserDtoMapperImpl());

        client = WebTestClient
                .bindToRouterFunction(new UserRouterRest().userRoutes(handler))
                .handlerStrategies(HandlerStrategies.builder()
                        .exceptionHandler(new GlobalErrorHandler(JsonMapper.builder().build()))
                        .build())
                .build();

        when(userUseCase.createUser(any(), any())).thenAnswer(inv -> {
            User user = inv.getArgument(0);
            return Mono.just(user.toBuilder().id(BigInteger.valueOf(15)).roleId(BigInteger.TWO).build());
        });
    }

    private WebTestClient.ResponseSpec post(String path, Object requestBody) {
        return client.post().uri("/api/v1/users" + path)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(requestBody)
                .exchange();
    }

    @Test
    void createOwnerReturns201WithLocation() {
        post("/owners", body)
                .expectStatus().isCreated()
                .expectHeader().location("/api/v1/users/15")
                .expectBody()
                .jsonPath("$.id").isEqualTo(15)
                .jsonPath("$.email").isEqualTo("ana@mail.com")
                .jsonPath("$.birthDate").isEqualTo("1995-04-10")
                .jsonPath("$.password").doesNotExist();

        verify(userUseCase).createUser(any(), eq(RoleName.OWNER));
    }

    @Test
    void createEmployeeUsesEmployeeRole() {
        post("/employees", body).expectStatus().isCreated();

        verify(userUseCase).createUser(any(), eq(RoleName.EMPLOYEE));
    }

    @Test
    void createClientUsesClientRole() {
        post("/clients", body).expectStatus().isCreated();

        verify(userUseCase).createUser(any(), eq(RoleName.CLIENT));
    }

    @Test
    void requestWithoutBodyReturns400() {
        client.post().uri("/api/v1/users/clients")
                .contentType(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody().jsonPath("$.code").isEqualTo("GEN001");

        verify(userUseCase, never()).createUser(any(), any());
    }

    @Test
    void domainValidationErrorsReturn400WithFieldList() {
        when(userUseCase.createUser(any(), any())).thenReturn(Mono.error(new ValidationException(List.of(
                new FieldError("email", ExceptionCodeEnum.USR007)))));

        post("/clients", body)
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.code").isEqualTo("GEN001")
                .jsonPath("$.errors[0].field").isEqualTo("email")
                .jsonPath("$.errors[0].message").isEqualTo(ExceptionCodeEnum.USR007.getDescription());
    }

    @Test
    void mapsRequestToDomainModel() {
        post("/clients", body).expectStatus().isCreated();

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userUseCase).createUser(captor.capture(), eq(RoleName.CLIENT));
        User user = captor.getValue();
        assertEquals("Ana", user.getName());
        assertEquals("Gómez", user.getLastName());
        assertEquals("1020304050", user.getDocumentNumber());
        assertEquals("+573001234567", user.getPhoneNumber());
        assertEquals(LocalDate.of(1995, 4, 10), user.getBirthDate());
        assertEquals("ana@mail.com", user.getEmail());
        assertEquals("Clave123", user.getPassword());
    }
}
