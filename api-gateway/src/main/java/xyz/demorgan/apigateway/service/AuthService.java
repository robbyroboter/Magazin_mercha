package xyz.demorgan.apigateway.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import xyz.demorgan.apigateway.client.UserClient;
import xyz.demorgan.apigateway.store.dto.UserAuthDTO;
import xyz.demorgan.apigateway.store.dto.UserCreateDTO;
import xyz.demorgan.apigateway.store.dto.UserToJWTDTO;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserClient userClient;
    private final PasswordEncoder passwordEncoder;

    public UserToJWTDTO register(UserCreateDTO dto) {
        dto.setPassword(passwordEncoder.encode(dto.getPassword()));
        return userClient.createUser(dto);
    }

    public UserToJWTDTO login(UserAuthDTO dto) {
        return userClient.authenticateUser(dto);
    }
}
