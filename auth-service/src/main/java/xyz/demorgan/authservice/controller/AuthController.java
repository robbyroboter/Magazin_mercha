package xyz.demorgan.authservice.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import xyz.demorgan.authservice.service.AuthService;
import xyz.demorgan.authservice.store.dto.*;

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



