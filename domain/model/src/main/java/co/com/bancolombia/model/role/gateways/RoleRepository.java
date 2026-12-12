package co.com.bancolombia.model.role.gateways;

import co.com.bancolombia.model.role.Role;
import reactor.core.publisher.Mono;

import java.math.BigInteger;

public interface RoleRepository {

    Mono<Role> findRoleByName(String name);
    Mono<Role> findRoleById(BigInteger id);
}
