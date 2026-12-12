package co.com.bancolombia.model.auth;

import co.com.bancolombia.model.role.RoleName;

import java.math.BigInteger;

public record Requester(BigInteger id, String role) {

    public boolean isAdmin() {
        return RoleName.ADMIN.equals(role);
    }

    public boolean isSelf(BigInteger userId) {
        return id != null && id.equals(userId) ;
    }
}
