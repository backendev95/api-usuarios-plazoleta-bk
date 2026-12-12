package co.com.bancolombia.jpa.adapter;

import co.com.bancolombia.jpa.entity.UserEntity;
import co.com.bancolombia.jpa.repository.UserJpaRepository;
import co.com.bancolombia.model.enums.ExceptionCodeEnum;
import co.com.bancolombia.model.exceptions.BusinessException;
import co.com.bancolombia.model.user.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.reactivecommons.utils.ObjectMapper;
import org.springframework.dao.DataIntegrityViolationException;

import java.math.BigInteger;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UserJpaRepositoryAdapterTest {

    private UserJpaRepository repository;
    private ObjectMapper mapper;
    private UserJpaRepositoryAdapter adapter;

    private final User user = User.builder()
            .id(BigInteger.ONE).name("Ana").email("ana@mail.com").documentNumber("1020304050").build();
    private final UserEntity entity = new UserEntity();

    @BeforeEach
    void setUp() {
        repository = mock(UserJpaRepository.class);
        mapper = mock(ObjectMapper.class);
        when(mapper.map(any(), eq(UserEntity.class))).thenReturn(entity);
        when(mapper.map(any(), eq(User.class))).thenReturn(user);
        adapter = new UserJpaRepositoryAdapter(repository, mapper);
    }

    /** Simula el error de MySQL cuando choca una llave única. */
    private DataIntegrityViolationException integrityError(String causeMessage) {
        return new DataIntegrityViolationException("could not execute statement",
                new RuntimeException(causeMessage));
    }

    // ------------------------- saveUser -------------------------

    @Test
    void saveUserReturnsSavedUser() {
        when(repository.save(entity)).thenReturn(entity);

        assertEquals(user, adapter.saveUser(user).block());
    }

    @Test
    void saveUserMapsDuplicatedEmail() {
        when(repository.save(entity)).thenThrow(integrityError("Duplicate entry for key 'UK_USUARIOS_CORREO'"));

        BusinessException exception = assertThrows(BusinessException.class, () -> adapter.saveUser(user).block());

        assertEquals(ExceptionCodeEnum.USR003, exception.getCode());
    }

    @Test
    void saveUserMapsDuplicatedDocument() {
        when(repository.save(entity)).thenThrow(integrityError("Duplicate entry for key 'uk_usuarios_documento'"));

        BusinessException exception = assertThrows(BusinessException.class, () -> adapter.saveUser(user).block());

        assertEquals(ExceptionCodeEnum.USR002, exception.getCode());
    }

    @Test
    void saveUserKeepsOtherIntegrityErrors() {
        DataIntegrityViolationException error = integrityError("Column 'nombre' cannot be null");
        when(repository.save(entity)).thenThrow(error);

        DataIntegrityViolationException thrown = assertThrows(DataIntegrityViolationException.class,
                () -> adapter.saveUser(user).block());

        assertSame(error, thrown);
    }

    @Test
    void saveUserKeepsIntegrityErrorWithoutMessage() {
        when(repository.save(entity)).thenThrow(integrityError(null));

        assertThrows(DataIntegrityViolationException.class, () -> adapter.saveUser(user).block());
    }

    // ------------------------- búsquedas -------------------------

    @Test
    void finbdByIdReturnsUserWhenFound() {
        when(repository.findById(BigInteger.ONE)).thenReturn(Optional.of(entity));

        assertEquals(user, adapter.finbdById(BigInteger.ONE).block());
    }

    @Test
    void finbdByIdIsEmptyWhenNotFound() {
        when(repository.findById(BigInteger.TWO)).thenReturn(Optional.empty());

        assertNull(adapter.finbdById(BigInteger.TWO).block());
    }

    @Test
    void finbdByEmailReturnsUser() {
        when(repository.findByEmail("ana@mail.com")).thenReturn(Optional.of(entity));

        assertEquals(user, adapter.finbdByEmail("ana@mail.com").block());
    }

    @Test
    void getUserByDocumentNumberReturnsUser() {
        when(repository.findByDocumentNumber("1020304050")).thenReturn(Optional.of(entity));

        assertEquals(user, adapter.getUserByDocumentNumber("1020304050").block());
    }

    @Test
    void getAllUsersReturnsEveryUser() {
        when(repository.findAll()).thenReturn(List.of(entity, entity));

        assertEquals(List.of(user, user), adapter.getAllUsers().collectList().block());
    }

    // ------------------------- updateUser -------------------------

    @Test
    void updateUserCopiesEditableFieldsAndSaves() {
        when(repository.findById(BigInteger.ONE)).thenReturn(Optional.of(entity));
        when(repository.save(entity)).thenReturn(entity);
        User changes = User.builder()
                .name("Ana María").lastName("Gómez").documentNumber("999999")
                .phoneNumber("+573000000000").email("nueva@mail.com").birthDate(LocalDate.of(1990, 1, 1))
                .build();

        assertEquals(user, adapter.updateUser(BigInteger.ONE, changes).block());

        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(mapper).map(captor.capture(), eq(UserEntity.class));
        User toSave = (User) captor.getValue();
        assertEquals(BigInteger.ONE, toSave.getId());                 // conserva el id del existente
        assertEquals("Ana María", toSave.getName());
        assertEquals("Gómez", toSave.getLastName());
        assertEquals("999999", toSave.getDocumentNumber());
        assertEquals("+573000000000", toSave.getPhoneNumber());
        assertEquals("nueva@mail.com", toSave.getEmail());
        assertEquals(LocalDate.of(1990, 1, 1), toSave.getBirthDate());
    }

    @Test
    void updateUserIsEmptyWhenUserDoesNotExist() {
        when(repository.findById(BigInteger.TWO)).thenReturn(Optional.empty());

        assertNull(adapter.updateUser(BigInteger.TWO, user).block());
        verify(repository, never()).save(any());
    }

    // ------------------------- existencia -------------------------

    @Test
    void existsUserByDocumentNumber() {
        when(repository.existsByDocumentNumber("1020304050")).thenReturn(true);

        assertTrue(adapter.existsUserByDocumentNumber("1020304050").block());
    }

    @Test
    void existsUserByEmail() {
        when(repository.existsByEmail("ana@mail.com")).thenReturn(false);

        assertFalse(adapter.existsUserByEmail("ana@mail.com").block());
    }

    @Test
    void existsUserByDocumentNumberAndIdNot() {
        when(repository.existsByDocumentNumberAndIdNot("1020304050", BigInteger.ONE)).thenReturn(true);

        assertTrue(adapter.existsUserByDocumentNumberAndIdNot("1020304050", BigInteger.ONE).block());
    }

    @Test
    void existsUserByEmailAndIdNot() {
        when(repository.existsByEmailAndIdNot("ana@mail.com", BigInteger.ONE)).thenReturn(false);

        assertFalse(adapter.existsUserByEmailAndIdNot("ana@mail.com", BigInteger.ONE).block());
    }
}
