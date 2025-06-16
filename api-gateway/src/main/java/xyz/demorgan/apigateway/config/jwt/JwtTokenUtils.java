package xyz.demorgan.apigateway.config.jwt;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;
import xyz.demorgan.apigateway.exceptions.JwtValidationException;
import xyz.demorgan.apigateway.store.dto.UserProfileDTO;

import javax.crypto.SecretKey;
import java.time.Duration;
import java.util.*;
import java.util.stream.Collectors;

@Component
public class JwtTokenUtils {

    private final Duration lifetime = Duration.ofDays(1);

    private final SecretKey secretKey;

    public JwtTokenUtils() {
        String secret = "your-very-secret-key-which-should-be-at-least-32-bytes-long!";
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes());
    }

    public String generateUserToken(UserProfileDTO user) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("id", user.getUserId());
        claims.put("roles", user.getRoleNames());
        claims.put("username", user.getUsername());

        Date issuedAt = new Date();
        Date expiration = new Date(issuedAt.getTime() + lifetime.toMillis());

        return Jwts.builder()
                .setSubject(user.getUsername())
                .setIssuer("api-gateway")
                .addClaims(claims)
                .setIssuedAt(issuedAt)
                .setExpiration(expiration)
                .signWith(secretKey, SignatureAlgorithm.HS256)
                .compact();
    }

    public String getUsernameFromToken(String token) {
        return getAllClaims(token).getSubject();
    }

    public Integer getUserIdFromToken(String token) {
        return getAllClaims(token).get("id", Integer.class);
    }

    @SuppressWarnings("unchecked")
    public List<String> getRolesFromToken(String token) {
        Object raw = getAllClaims(token).get("roles");
        if (raw instanceof Collection<?>) {
            return ((Collection<?>) raw).stream()
                    .map(Object::toString)
                    .collect(Collectors.toList());
        }
        return Collections.emptyList();
    }

    public boolean validateToken(String token) {
        try {
            getAllClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException ex) {
            return false;
        }
    }

    private Claims getAllClaims(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(secretKey)
                    .build()
                    .parseSignedClaims(token).getPayload();
        } catch (JwtException e) {
            throw new JwtValidationException("Invalid token", e);
        }
    }
}
