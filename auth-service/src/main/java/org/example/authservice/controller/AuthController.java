package org.example.authservice.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.authservice.store.dto.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.example.authservice.service.AuthService;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @PostMapping("/register")
    public TokenAnswerDto register(@Valid @RequestBody UserCreateDTO dto) {
        return authService.register(dto);
    }

    @PostMapping("/login")
    public TokenAnswerDto login(@Valid @RequestBody UserAuthDTO dto) {
        return authService.login(dto);
    }
    @PostMapping("/validate")
    public ResponseEntity<TokenValidateResponseDTO> validate(
            @Valid @RequestBody TokenValidateRequestDTO body) {
        TokenValidateResponseDTO resp = authService.validateToken(body.getToken());
        return ResponseEntity.ok(resp);
    }
}



