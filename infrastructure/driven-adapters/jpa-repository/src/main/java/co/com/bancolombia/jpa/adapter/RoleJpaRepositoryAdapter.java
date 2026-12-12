package co.com.bancolombia.jpa.adapter;

import co.com.bancolombia.jpa.entity.RoleEntity;
import co.com.bancolombia.jpa.entity.UserEntity;
import co.com.bancolombia.jpa.helper.AdapterOperations;
import co.com.bancolombia.jpa.repository.RoleJpaRepository;
import co.com.bancolombia.jpa.repository.UserJpaRepository;
import co.com.bancolombia.model.role.Role;
import co.com.bancolombia.model.role.gateways.RoleRepository;
import co.com.bancolombia.model.user.User;
import org.reactivecommons.utils.ObjectMapper;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.math.BigInteger;
import java.util.Optional;
import java.util.concurrent.Callable;

@Repository
public class RoleJpaRepositoryAdapter extends AdapterOperations<Role, RoleEntity, BigInteger, RoleJpaRepository> implements RoleRepository {

    public RoleJpaRepositoryAdapter(RoleJpaRepository repository, ObjectMapper mapper) {
        super(repository, mapper, d -> mapper.map(d, Role.class));
    }

    @Override
    public Mono<Role> findRoleByName(String name) {
        return optional(() -> repository.findByName(name));
    }

    @Override
    public Mono<Role> findRoleById(BigInteger id) {
        return optional(() -> repository.findById(id));
    }

    private <T> Mono<T> bloquing(Callable<T> callable) {
        return Mono.fromCallable(callable).subscribeOn(Schedulers.boundedElastic());
    }

    private Mono<Role> optional(Callable<Optional<RoleEntity>> callable) {
        return bloquing(callable)
                .flatMap(Mono::justOrEmpty)
                .map(this::toEntity);
    }
}
