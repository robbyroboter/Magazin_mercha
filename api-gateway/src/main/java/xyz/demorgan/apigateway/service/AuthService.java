package xyz.demorgan.apigateway.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import xyz.demorgan.apigateway.client.UserClient;
import xyz.demorgan.apigateway.config.jwt.JwtTokenUtils;
import xyz.demorgan.apigateway.store.dto.TokenAnswerDto;
import xyz.demorgan.apigateway.store.dto.UserAuthDTO;
import xyz.demorgan.apigateway.store.dto.UserCreateDTO;
import xyz.demorgan.apigateway.store.dto.UserToJWTDTO;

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