package xyz.demorgan.authservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import xyz.demorgan.authservice.client.UserClient;
import xyz.demorgan.authservice.config.jwt.JwtTokenUtils;
import xyz.demorgan.authservice.store.dto.*;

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

}