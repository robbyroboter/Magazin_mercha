package xyz.demorgan.apigateway.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import xyz.demorgan.apigateway.service.AuthService;
import xyz.demorgan.apigateway.store.dto.TokenAnswerDto;
import xyz.demorgan.apigateway.store.dto.UserAuthDTO;
import xyz.demorgan.apigateway.store.dto.UserCreateDTO;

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
}



