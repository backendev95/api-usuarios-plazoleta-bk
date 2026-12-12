package co.com.bancolombia.model.auth;

import co.com.bancolombia.model.role.RoleName;
import org.junit.jupiter.api.Test;

import java.math.BigInteger;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RequesterTest {

    @Test
    void isAdminWhenRoleIsAdministrador() {
        assertTrue(new Requester(BigInteger.ONE, RoleName.ADMIN).isAdmin());
    }

    @Test
    void isNotAdminWithOtherRole() {
        assertFalse(new Requester(BigInteger.ONE, RoleName.CLIENT).isAdmin());
    }

    @Test
    void isSelfWhenIdsMatch() {
        assertTrue(new Requester(BigInteger.TEN, RoleName.CLIENT).isSelf(BigInteger.TEN));
    }

    @Test
    void isNotSelfWhenIdsDiffer() {
        assertFalse(new Requester(BigInteger.TEN, RoleName.CLIENT).isSelf(BigInteger.ONE));
    }

    @Test
    void isNotSelfWhenRequesterIdIsNull() {
        assertFalse(new Requester(null, RoleName.CLIENT).isSelf(BigInteger.ONE));
    }
}
