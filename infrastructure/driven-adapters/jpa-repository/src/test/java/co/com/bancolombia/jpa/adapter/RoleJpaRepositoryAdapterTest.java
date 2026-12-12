package co.com.bancolombia.jpa.adapter;

import co.com.bancolombia.jpa.entity.RoleEntity;
import co.com.bancolombia.jpa.repository.RoleJpaRepository;
import co.com.bancolombia.model.role.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.reactivecommons.utils.ObjectMapper;

import java.math.BigInteger;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class RoleJpaRepositoryAdapterTest {

    private RoleJpaRepository repository;
    private RoleJpaRepositoryAdapter adapter;

    private final Role role = Role.builder().id(BigInteger.TWO).name("PROPIETARIO").build();
    private final RoleEntity entity = new RoleEntity(BigInteger.TWO, "PROPIETARIO", "Dueño");

    @BeforeEach
    void setUp() {
        repository = mock(RoleJpaRepository.class);
        ObjectMapper mapper = mock(ObjectMapper.class);
        when(mapper.map(any(), eq(Role.class))).thenReturn(role);
        adapter = new RoleJpaRepositoryAdapter(repository, mapper);
    }

    @Test
    void findRoleByNameReturnsRole() {
        when(repository.findByName("PROPIETARIO")).thenReturn(Optional.of(entity));

        assertEquals(role, adapter.findRoleByName("PROPIETARIO").block());
    }

    @Test
    void findRoleByNameIsEmptyWhenNotFound() {
        when(repository.findByName("NO_EXISTE")).thenReturn(Optional.empty());

        assertNull(adapter.findRoleByName("NO_EXISTE").block());
    }

    @Test
    void findRoleByIdReturnsRole() {
        when(repository.findById(BigInteger.TWO)).thenReturn(Optional.of(entity));

        assertEquals(role, adapter.findRoleById(BigInteger.TWO).block());
    }
}
