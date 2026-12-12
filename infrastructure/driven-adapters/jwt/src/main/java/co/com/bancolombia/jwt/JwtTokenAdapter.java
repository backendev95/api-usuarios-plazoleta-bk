package co.com.bancolombia.jwt;

import co.com.bancolombia.model.auth.Auth;
import co.com.bancolombia.model.auth.AuthenticatedUser;
import co.com.bancolombia.model.auth.gateways.AuthRepository;
import co.com.bancolombia.model.enums.ExceptionCodeEnum;
import co.com.bancolombia.model.exceptions.BusinessException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.math.BigInteger;
import java.time.Instant;
import java.util.Date;

@Component
public class JwtTokenAdapter implements AuthRepository {

    static final String ISSUER = "api-usuarios";
    static final String CLAIM_EMAIL = "email";
    static final String CLAIM_ROLE = "role";

    private final SecretKey secretKey;
    private final long expiration;

    public JwtTokenAdapter(@Value("${jwt.secret}") String jwtSecret, @Value("${jwt.expiration:3600000}") long  expiration) {
        this.secretKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtSecret));
        this.expiration = expiration;
    }

    @Override
    public Auth generateAuth(AuthenticatedUser user) {

        Instant now = Instant.now();
        Instant expiresAt = now.plusMillis(expiration);

        String token = Jwts.builder()
                .issuer(ISSUER)
                .subject(String.valueOf(user.id()))
                .claim(CLAIM_EMAIL, user.email())
                .claim(CLAIM_ROLE, user.role())
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiresAt))
                .signWith(secretKey, Jwts.SIG.HS256)
                .compact();

        return new Auth(token, expiresAt);
    }

    @Override
    public AuthenticatedUser validateToken(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(secretKey)
                    .requireIssuer(ISSUER)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            String subject = claims.getSubject();
            String role  = claims.get(CLAIM_ROLE, String.class);
            if (subject == null || role == null) {
                throw new BusinessException(ExceptionCodeEnum.AUT002);
            }
            return new AuthenticatedUser(new BigInteger(subject), claims.get(CLAIM_EMAIL, String.class), role);

        } catch (JwtException | IllegalArgumentException e) {
            throw new BusinessException(ExceptionCodeEnum.AUT002);
        }
    }
}
