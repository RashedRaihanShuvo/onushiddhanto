package com.onushiddhanto.security;

import com.onushiddhanto.config.JwtProperties;
import com.onushiddhanto.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.Map;
import java.util.function.Function;

/**
 * Issues and validates JSON Web Tokens using the jjwt 0.12.x API.
 *
 * <p>Access tokens carry {@code userId}, {@code role}, and {@code name} claims
 * and expire in 15 minutes. Refresh tokens are opaque UUIDs stored in the DB
 * and are not issued here.</p>
 */
@Service
public class JwtService {

    private final JwtProperties properties;
    private final SecretKey signingKey;

    public JwtService(JwtProperties properties) {
        this.properties = properties;
        this.signingKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(properties.secret()));
    }

    /**
     * Generates a signed access token for the given user.
     * Payload: sub=email, userId, role, name — expiry from {@code app.jwt.expiration-ms}.
     */
    public String generateAccessToken(User user) {
        Map<String, Object> claims = Map.of(
                "userId", user.getId().toString(),
                "role", user.getRole().name(),
                "name", user.getName()
        );
        return buildToken(user.getEmail(), claims, properties.expirationMs());
    }

    public String extractSubject(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public String extractUserId(String token) {
        return extractClaim(token, c -> c.get("userId", String.class));
    }

    public <T> T extractClaim(String token, Function<Claims, T> resolver) {
        return resolver.apply(parseAllClaims(token));
    }

    /**
     * @return {@code true} if the token is well-formed, correctly signed and
     *         matches the given subject (email); {@code false} otherwise.
     */
    public boolean isTokenValid(String token, String expectedSubject) {
        try {
            Claims claims = parseAllClaims(token);
            return expectedSubject.equals(claims.getSubject())
                    && claims.getExpiration().after(new Date());
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    private String buildToken(String subject, Map<String, Object> claims, long ttlMs) {
        Date now = new Date();
        return Jwts.builder()
                .claims(claims)
                .subject(subject)
                .issuer(properties.issuer())
                .issuedAt(now)
                .expiration(new Date(now.getTime() + ttlMs))
                .signWith(signingKey)
                .compact();
    }

    private Claims parseAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
