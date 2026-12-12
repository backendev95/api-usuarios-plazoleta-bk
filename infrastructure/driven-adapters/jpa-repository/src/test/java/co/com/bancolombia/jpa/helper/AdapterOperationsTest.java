package co.com.bancolombia.jpa.helper;

import co.com.bancolombia.jpa.adapter.UserJpaRepositoryAdapter;
import co.com.bancolombia.jpa.entity.UserEntity;
import co.com.bancolombia.jpa.repository.UserJpaRepository;
import co.com.bancolombia.model.user.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.reactivecommons.utils.ObjectMapper;
import org.springframework.data.domain.Example;

import java.math.BigInteger;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** Prueba la clase base del scaffold usando el adaptador real de usuarios. */
class AdapterOperationsTest {

    private UserJpaRepository repository;
    private UserJpaRepositoryAdapter adapter;

    private final User user = User.builder().id(BigInteger.ONE).email("ana@mail.com").build();
    private final UserEntity entity = new UserEntity();

    @BeforeEach
    void setUp() {
        repository = mock(UserJpaRepository.class);
        ObjectMapper mapper = mock(ObjectMapper.class);
        when(mapper.map(any(), eq(UserEntity.class))).thenReturn(entity);   // User → UserEntity
        when(mapper.map(any(), eq(User.class))).thenReturn(user);           // UserEntity → User
        adapter = new UserJpaRepositoryAdapter(repository, mapper);
    }

    @Test
    void saveConvertsAndSaves() {
        when(repository.save(entity)).thenReturn(entity);

        assertEquals(user, adapter.save(user));
    }

    @Test
    void saveAllEntitiesConvertsAndSavesAll() {
        doReturn(List.of(entity, entity)).when(repository).saveAll(any());

        assertEquals(List.of(user, user), adapter.saveAllEntities(List.of(user, user)));
    }

    @Test
    void findByIdReturnsEntityWhenFound() {
        when(repository.findById(BigInteger.ONE)).thenReturn(Optional.of(entity));

        assertEquals(user, adapter.findById(BigInteger.ONE));
    }

    @Test
    void findByIdReturnsNullWhenNotFound() {
        when(repository.findById(BigInteger.TWO)).thenReturn(Optional.empty());

        assertNull(adapter.findById(BigInteger.TWO));
    }

    @Test
    void findByExampleConvertsResults() {
        doReturn(List.of(entity)).when(repository).findAll(any(Example.class));

        assertEquals(List.of(user), adapter.findByExample(user));
    }

    @Test
    void findAllConvertsResults() {
        when(repository.findAll()).thenReturn(List.of(entity, entity));

        assertEquals(List.of(user, user), adapter.findAll());
    }
}
