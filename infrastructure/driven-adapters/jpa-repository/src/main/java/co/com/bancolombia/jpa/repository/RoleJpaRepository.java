package co.com.bancolombia.jpa.repository;

import co.com.bancolombia.jpa.entity.RoleEntity;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.QueryByExampleExecutor;

import java.math.BigInteger;
import java.util.Optional;

public interface RoleJpaRepository extends CrudRepository<RoleEntity, BigInteger>, QueryByExampleExecutor<RoleEntity> {

    Optional<RoleEntity> findByName(String name);
}
