package co.com.bancolombia.model.user.gateways;

import co.com.bancolombia.model.user.User;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.math.BigInteger;

public interface UserRepository {

    Mono<User> saveUser(User user);
    Mono<User> finbdById(BigInteger id);
    Mono<User> finbdByEmail(String email);
    Mono<User> updateUser(BigInteger id, User user);
    Mono<User> getUserByDocumentNumber(String documentNumber);
    Flux<User> getAllUsers();
    Mono<Boolean> existsUserByDocumentNumber(String documentNumber);
    Mono<Boolean> existsUserByEmail(String emial);
    Mono<Boolean> existsUserByDocumentNumberAndIdNot(String documentNumber, BigInteger id);
    Mono<Boolean> existsUserByEmailAndIdNot(String emial, BigInteger id);

}
