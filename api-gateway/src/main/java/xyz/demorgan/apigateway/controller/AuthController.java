package xyz.demorgan.apigateway.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;
import xyz.demorgan.apigateway.service.AuthService;
import xyz.demorgan.apigateway.store.dto.UserAuthDTO;
import xyz.demorgan.apigateway.store.dto.UserCreateDTO;
import xyz.demorgan.apigateway.store.dto.UserToJWTDTO;

import java.util.Map;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @GetMapping("/fallback/auth")
    public Mono<ServerResponse> authFallback() {
        return ServerResponse
                .status(HttpStatus.SERVICE_UNAVAILABLE)
                .bodyValue(Map.of("error", "auth service is unavailable"));
    }

    @PostMapping("/register")
    public Mono<UserToJWTDTO> register(@Valid @RequestBody UserCreateDTO dto) {
        return Mono.just(authService.register(dto));
    }

    @PostMapping("/login")
    public Mono<UserToJWTDTO> login(@Valid @RequestBody UserAuthDTO dto) {
        return Mono.just(authService.login(dto));
    }
}



