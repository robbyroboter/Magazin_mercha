package xyz.demorgan.userservice.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import xyz.demorgan.userservice.service.UserServiceInternal;
import xyz.demorgan.userservice.store.dto.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class UserControllerInternal {

    private final UserServiceInternal userServiceInternal;

    @PostMapping("/register")
    public ResponseEntity<UserToJWTDTO> createUser(@RequestBody @Valid UserCreateDTO dto) {
        return ResponseEntity.ok(userServiceInternal.createUser(dto));
    }

    @PostMapping("/login")
    public ResponseEntity<UserToJWTDTO> authenticateUser(@RequestBody @Valid UserAuthDTO dto) {
        return ResponseEntity.ok(userServiceInternal.authenticateUser(dto));
    }
}