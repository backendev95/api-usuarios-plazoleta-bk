package co.com.bancolombia.jwt;

import co.com.bancolombia.model.auth.Auth;
import co.com.bancolombia.model.auth.AuthenticatedUser;
import co.com.bancolombia.model.enums.ExceptionCodeEnum;
import co.com.bancolombia.model.exceptions.BusinessException;
import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;

import javax.crypto.SecretKey;
import java.math.BigInteger;
import java.time.Instant;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtTokenAdapterTest {

    /** Solo para pruebas: 34 bytes en Base64. */
    private static final String SECRET = "dGVzdC1zZWNyZXQtcGxhem9sZXRhLTMyLWJ5dGVzLW1pbg==";
    private static final SecretKey KEY = Keys.hmacShaKeyFor(Decoders.BASE64.decode(SECRET));

    private final JwtTokenAdapter adapter = new JwtTokenAdapter(SECRET, 60_000);

    /** Arma un token firmado con la misma clave, para probar casos que el adaptador no genera. */
    private JwtBuilder tokenBuilder() {
        return Jwts.builder()
                .issuer(JwtTokenAdapter.ISSUER)
                .expiration(Date.from(Instant.now().plusSeconds(60)));
    }

    private void assertInvalid(String token) {
        BusinessException exception = assertThrows(BusinessException.class, () -> adapter.validateToken(token));
        assertEquals(ExceptionCodeEnum.AUT002, exception.getCode());
    }

    @Test
    void generatedTokenCanBeValidated() {
        AuthenticatedUser user = new AuthenticatedUser(BigInteger.TEN, "ana@mail.com", "PROPIETARIO");

        Auth auth = adapter.generateAuth(user);

        assertTrue(auth.expiration().isAfter(Instant.now()));
        assertEquals(user, adapter.validateToken(auth.token()));
    }

    @Test
    void malformedTokenIsRejected() {
        assertInvalid("esto-no-es-un-jwt");
    }

    @Test
    void nullTokenIsRejected() {
        assertInvalid(null);
    }

    @Test
    void tokenSignedWithAnotherKeyIsRejected() {
        SecretKey otherKey = Keys.hmacShaKeyFor("otra-clave-de-pruebas-con-32-bytes!!".getBytes());
        assertInvalid(tokenBuilder().subject("1").claim("role", "CLIENTE").signWith(otherKey).compact());
    }

    @Test
    void tokenFromAnotherIssuerIsRejected() {
        assertInvalid(Jwts.builder().issuer("otro").subject("1").claim("role", "CLIENTE")
                .expiration(Date.from(Instant.now().plusSeconds(60))).signWith(KEY).compact());
    }

    @Test
    void tokenWithoutSubjectIsRejected() {
        assertInvalid(tokenBuilder().claim("role", "CLIENTE").signWith(KEY).compact());
    }

    @Test
    void tokenWithoutRoleIsRejected() {
        assertInvalid(tokenBuilder().subject("1").signWith(KEY).compact());
    }

    @Test
    void tokenWithNonNumericSubjectIsRejected() {
        assertInvalid(tokenBuilder().subject("abc").claim("role", "CLIENTE").signWith(KEY).compact());
    }
}
