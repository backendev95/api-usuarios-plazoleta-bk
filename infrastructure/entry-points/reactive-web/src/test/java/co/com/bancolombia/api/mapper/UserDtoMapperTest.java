package co.com.bancolombia.api.mapper;

import co.com.bancolombia.api.dto.request.CreateUserRequest;
import co.com.bancolombia.api.dto.request.PatchUserRequest;
import co.com.bancolombia.api.dto.request.UpdateUserRequest;
import co.com.bancolombia.api.dto.response.UserResponse;
import co.com.bancolombia.model.user.User;
import org.junit.jupiter.api.Test;

import java.math.BigInteger;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/** Cubre también las ramas de null que genera MapStruct. */
class UserDtoMapperTest {

    private final UserDtoMapper mapper = new UserDtoMapperImpl();

    // ------------------------- CreateUserRequest -------------------------

    @Test
    void createRequestToModel() {
        User user = mapper.toModel(new CreateUserRequest("Ana", "Gómez", "1020304050", "+573001234567",
                LocalDate.of(1995, 4, 10), "ana@mail.com", "Clave123"));

        assertEquals("Ana", user.getName());
        assertEquals("Gómez", user.getLastName());
        assertEquals("1020304050", user.getDocumentNumber());
        assertEquals("+573001234567", user.getPhoneNumber());
        assertEquals(LocalDate.of(1995, 4, 10), user.getBirthDate());
        assertEquals("ana@mail.com", user.getEmail());
        assertEquals("Clave123", user.getPassword());
    }

    @Test
    void nullCreateRequestIsNull() {
        assertNull(mapper.toModel((CreateUserRequest) null));
    }

    @Test
    void createRequestToStringHidesPassword() {
        String text = new CreateUserRequest(null, null, null, null, null, "ana@mail.com", "Clave123").toString();

        assertEquals(false, text.contains("Clave123"));
    }

    // ------------------------- UpdateUserRequest -------------------------

    @Test
    void updateRequestToModel() {
        User user = mapper.toModel(new UpdateUserRequest(BigInteger.ONE, "Ana", "Gómez", "1020304050",
                "1995-04-10", "CLIENTE"));

        assertEquals(BigInteger.ONE, user.getId());
        assertEquals("Ana", user.getName());
        assertEquals("Gómez", user.getLastName());
        assertEquals("1020304050", user.getDocumentNumber());
        assertEquals(LocalDate.of(1995, 4, 10), user.getBirthDate());
    }

    @Test
    void updateRequestWithoutBirthDate() {
        User user = mapper.toModel(new UpdateUserRequest(null, null, null, null, null, null));

        assertNull(user.getBirthDate());
    }

    @Test
    void nullUpdateRequestIsNull() {
        assertNull(mapper.toModel((UpdateUserRequest) null));
    }

    // ------------------------- PatchUserRequest -------------------------

    @Test
    void patchRequestToModel() {
        User user = mapper.toModel(new PatchUserRequest(BigInteger.ONE, "Ana", "Gómez", "1020304050",
                "+573001234567", "ana@mail.com", "1995-04-10", BigInteger.TWO));

        assertEquals(BigInteger.ONE, user.getId());
        assertEquals("Ana", user.getName());
        assertEquals("Gómez", user.getLastName());
        assertEquals("1020304050", user.getDocumentNumber());
        assertEquals("+573001234567", user.getPhoneNumber());
        assertEquals("ana@mail.com", user.getEmail());
        assertEquals(LocalDate.of(1995, 4, 10), user.getBirthDate());
        assertEquals(BigInteger.TWO, user.getRoleId());
    }

    @Test
    void patchRequestWithoutBirthDate() {
        User user = mapper.toModel(new PatchUserRequest(null, null, null, null, null, null, null, null));

        assertNull(user.getBirthDate());
    }

    @Test
    void nullPatchRequestIsNull() {
        assertNull(mapper.toModel((PatchUserRequest) null));
    }

    // ------------------------- UserResponse -------------------------

    @Test
    void userToResponse() {
        UserResponse response = mapper.toResponse(User.builder()
                .id(BigInteger.valueOf(15)).name("Ana").lastName("Gómez").documentNumber("1020304050")
                .phoneNumber("+573001234567").email("ana@mail.com").birthDate(LocalDate.of(1995, 4, 10))
                .password("$2a$hash").roleId(BigInteger.TWO)
                .build());

        assertEquals(BigInteger.valueOf(15), response.id());
        assertEquals("Ana", response.name());
        assertEquals("Gómez", response.lastName());
        assertEquals("1020304050", response.documentNumber());
        assertEquals("+573001234567", response.phoneNumber());
        assertEquals("ana@mail.com", response.email());
        assertEquals("1995-04-10", response.birthDate());
        assertEquals(BigInteger.TWO, response.roleId());
    }

    @Test
    void userWithoutBirthDateToResponse() {
        assertNull(mapper.toResponse(new User()).birthDate());
    }

    @Test
    void nullUserIsNull() {
        assertNull(mapper.toResponse(null));
    }
}
