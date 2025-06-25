package xyz.demorgan.authservice.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import xyz.demorgan.authservice.service.AuthService;
import xyz.demorgan.authservice.store.dto.*;

import java.util.Map;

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



