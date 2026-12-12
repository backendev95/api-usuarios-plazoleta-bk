package co.com.bancolombia.model.auth.gateways;

import co.com.bancolombia.model.auth.Auth;
import co.com.bancolombia.model.auth.AuthenticatedUser;

public interface AuthRepository {

    Auth generateAuth(AuthenticatedUser user);

    AuthenticatedUser validateToken(String token);
}
