package co.com.bancolombia.jpa.repository;

import co.com.bancolombia.jpa.entity.UserEntity;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.QueryByExampleExecutor;

import java.math.BigInteger;
import java.util.Optional;

public interface UserJpaRepository extends CrudRepository<UserEntity, BigInteger>, QueryByExampleExecutor<UserEntity> {

    Optional<UserEntity> findByDocumentNumber(String documentNumber);
    Optional<UserEntity> findByEmail(String email);
    boolean existsByDocumentNumber(String documentNumber);
    boolean existsByDocumentNumberAndIdNot(String documentNumber, BigInteger id);
    boolean existsByEmail(String email);
    boolean existsByEmailAndIdNot(String email, BigInteger id);
}
