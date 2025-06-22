package xyz.demorgan.productservice.config.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Component
public class JwtUtil {
    private SecretKey secretKey;

    @Value("${jwt.secret}")
    public void setSecretKey(String secret) {
        this.secretKey = new SecretKeySpec(secret.getBytes(), "HmacSHA256");
    }


    public boolean validateToken(String token) {
        try {
            getAllClaimsFromToken(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public List<String> getRolesFromToken(String token) {
        Claims claims = getAllClaimsFromToken(token);
        if (claims == null) {
            throw new IllegalArgumentException("Claims is null");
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
                throw new IllegalArgumentException("Role is not a String");
            }
        }

        return roles;
    }

    public String getUsernameFromToken(String token) {
        Claims claims = getAllClaimsFromToken(token);
        if (claims == null) {
            throw new IllegalArgumentException("Claims is null");
        }
        return claims.getSubject();
    }

    public Integer getUserIdFromToken(String token) {
        Claims claims = getAllClaimsFromToken(token);
        if (claims == null) {
            throw new IllegalArgumentException("Claims is null");
        }
        return claims.get("id", Integer.class);
    }

    private Claims getAllClaimsFromToken(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(secretKey)
                    .build()
                    .parseSignedClaims(token).getPayload();
        } catch (JwtException e) {
            throw new IllegalArgumentException("Invalid token", e);
        }
    }
}