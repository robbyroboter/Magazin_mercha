package org.example.authservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.authservice.config.jwt.JwtTokenUtils;
import org.example.authservice.store.dto.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.example.authservice.client.UserClient;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserClient userClient;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenUtils jwtTokenUtils;

    public TokenAnswerDto register(UserCreateDTO dto) {
        dto.setPassword(passwordEncoder.encode(dto.getPassword()));
        UserToJWTDTO userToJWTDTO = userClient.createUser(dto);
        return new TokenAnswerDto(jwtTokenUtils.generateUserToken(userToJWTDTO));
    }

    public TokenAnswerDto login(UserAuthDTO dto) {
        UserToJWTDTO userToJWTDTO = userClient.authenticateUser(dto);
        return new TokenAnswerDto(jwtTokenUtils.generateUserToken(userToJWTDTO));
    }

    public TokenValidateResponseDTO validateToken(String token) {
        boolean valid = jwtTokenUtils.validateToken(token);
        if (!valid) {
            return TokenValidateResponseDTO.builder()
                    .valid(false)
                    .build();
        }
        String username = jwtTokenUtils.getUsernameFromToken(token);
        Integer userId = jwtTokenUtils.getUserIdFromToken(token);
        List<String> roles = jwtTokenUtils.getRolesFromToken(token);
        long expiresAt = jwtTokenUtils.getAllClaims(token).getExpiration().getTime();

        return TokenValidateResponseDTO.builder()
                .valid(true)
                .username(username)
                .userId(userId)
                .roles(roles)
                .expiresAt(expiresAt)
                .build();
    }
}