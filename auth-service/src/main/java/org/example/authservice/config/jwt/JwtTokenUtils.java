package org.example.authservice.config.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import org.example.authservice.exceptions.JwtValidationException;
import org.example.authservice.store.dto.UserToJWTDTO;
import org.springframework.stereotype.Component;


import javax.crypto.SecretKey;
import java.time.Duration;
import java.util.*;

@Component
public class JwtTokenUtils {

    private final Duration lifetime = Duration.ofDays(30);
    private final SecretKey secretKey = Jwts.SIG.HS256.key().build();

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

    public Claims getAllClaims(String token) throws JwtException {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public boolean validateToken(String token) {
        try {
            getAllClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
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