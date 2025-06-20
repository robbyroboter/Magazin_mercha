package xyz.demorgan.authservice.config.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import xyz.demorgan.authservice.exceptions.JwtValidationException;
import xyz.demorgan.authservice.store.dto.UserToJWTDTO;


import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.time.Duration;
import java.util.*;

@Component
public class JwtTokenUtils {

    private final Duration lifetime = Duration.ofDays(30);

    private SecretKey secretKey;

    @Value("${jwt.secret}")
    public void setSecretKey(String secret) {
        this.secretKey = new SecretKeySpec(secret.getBytes(), "HmacSHA256");
    }

    public String generateUserToken(UserToJWTDTO user) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("id", user.getUserId());
        claims.put("roles", user.getRoleNames());
        claims.put("username", user.getUsername());

        Date issuedAt = new Date();
        Date expiration = new Date(issuedAt.getTime() + lifetime.toMillis());

        return Jwts.builder()
                .subject(user.getUsername())
                .issuer("auth-service")
                .claims(claims)
                .issuedAt(issuedAt)
                .expiration(expiration)
                .signWith(secretKey)
                .compact();
    }

    public String getUsernameFromToken(String token) {
        Claims claims = getAllClaimsFromToken(token);
        if (claims == null) {
            throw new JwtValidationException("Claims is null");
        }
        return claims.getSubject();
    }

    public Integer getUserIdFromToken(String token) {
        Claims claims = getAllClaimsFromToken(token);
        if (claims == null) {
            throw new JwtValidationException("Claims is null");
        }
        return claims.get("id", Integer.class);
    }

    public List<String> getRolesFromToken(String token) {
        Claims claims = getAllClaimsFromToken(token);
        if (claims == null) {
            throw new JwtValidationException("Claims is null");
        }

        List<?> rolesList = claims.get("roles", List.class);
        if (rolesList == null) {
            return Collections.emptyList();
        }

        List<String> roles = new ArrayList<>();
        for (Object roleObj : rolesList) {
            if (roleObj instanceof String) {
                roles.add((String) roleObj);
            } else {
                throw new JwtValidationException("Role is not a String");
            }
        }

        return roles;
    }

    public boolean isTokenExpired(String token) {
        Claims claims = getAllClaimsFromToken(token);
        if (claims == null) {
            throw new JwtValidationException("Claims is null");
        }
        Date expiration = claims.getExpiration();
        return expiration != null && expiration.before(new Date());
    }


    private Claims getAllClaimsFromToken(String token) {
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