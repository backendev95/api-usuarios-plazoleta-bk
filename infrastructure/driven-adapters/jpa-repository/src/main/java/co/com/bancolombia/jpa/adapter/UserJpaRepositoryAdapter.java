package co.com.bancolombia.jpa.adapter;

import co.com.bancolombia.jpa.entity.UserEntity;
import co.com.bancolombia.jpa.helper.AdapterOperations;
import co.com.bancolombia.jpa.repository.UserJpaRepository;
import co.com.bancolombia.model.enums.ExceptionCodeEnum;
import co.com.bancolombia.model.exceptions.BusinessException;
import co.com.bancolombia.model.user.User;
import co.com.bancolombia.model.user.gateways.UserRepository;
import org.reactivecommons.utils.ObjectMapper;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.math.BigInteger;
import java.util.Optional;
import java.util.concurrent.Callable;

@Repository
public class UserJpaRepositoryAdapter extends AdapterOperations<User, UserEntity, BigInteger, UserJpaRepository> implements UserRepository
{

    public UserJpaRepositoryAdapter(UserJpaRepository repository, ObjectMapper mapper) {
        super(repository, mapper, d -> mapper.map(d, User.class));
    }

    @Override
    public Mono<User> saveUser(User user) {
        return bloquing(() -> save(user))
                .onErrorMap(DataIntegrityViolationException.class, this::mapIntegrityError);
    }

    @Override
    public Mono<User> finbdById(BigInteger id) {
        return optional(() -> repository.findById(id));
    }

    @Override
    public Mono<User> finbdByEmail(String email) {
        return optional(() -> repository.findByEmail(email));
    }

    @Override
    public Mono<User> updateUser(BigInteger id, User user) {
        return Mono.fromCallable(() -> updateUser(id, user)
                        .map(existing -> {
                            existing.setName(user.getName());
                            existing.setLastName(user.getLastName());
                            existing.setDocumentNumber(user.getDocumentNumber());
                            existing.setPhoneNumber(user.getPhoneNumber());
                            existing.setEmail(user.getEmail());
                            existing.setBirthDate(user.getBirthDate());
                            return save(existing);
                        }))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMap(Mono::from);
    }

    @Override
    public Mono<User> getUserByDocumentNumber(String documentNumber) {
        return optional(() -> repository.findByDocumentNumber(documentNumber));
    }

    @Override
    public Flux<User> getAllUsers() {
        return Mono.fromCallable(this::findAll)
                .subscribeOn(Schedulers.boundedElastic())
                .flatMapMany(Flux::fromIterable);
    }

    @Override
    public Mono<Boolean> existsUserByDocumentNumber(String documentNumber) {
        return bloquing(() -> repository.existsByDocumentNumber(documentNumber));
    }

    @Override
    public Mono<Boolean> existsUserByEmail(String emial) {
        return bloquing(() -> repository.existsByEmail(emial));
    }

    @Override
    public Mono<Boolean> existsUserByDocumentNumberAndIdNot(String documentNumber, BigInteger id) {
        return bloquing(() -> repository.existsByDocumentNumberAndIdNot(documentNumber, id));
    }

    @Override
    public Mono<Boolean> existsUserByEmailAndIdNot(String emial, BigInteger id) {
        return bloquing(() -> repository.existsByEmailAndIdNot(emial, id));
    }

    private <T> Mono<T> bloquing(Callable<T> callable) {
        return Mono.fromCallable(callable).subscribeOn(Schedulers.boundedElastic());
    }

    private Mono<User> optional(Callable<Optional<UserEntity>> callable) {
        return bloquing(callable)
                .flatMap(Mono::justOrEmpty)
                .map(this::toEntity);
    }

    private Throwable mapIntegrityError(DataIntegrityViolationException exception) {
        String cause = String.valueOf(exception.getMostSpecificCause().getMessage()).toLowerCase();
        if (cause.contains(UserEntity.UK_EMAIL)) {
            return new BusinessException(ExceptionCodeEnum.USR003);
        }
        if (cause.contains(UserEntity.UK_DOCUMENT)) {
            return new BusinessException(ExceptionCodeEnum.USR002);
        }
        return exception;
    }
}
