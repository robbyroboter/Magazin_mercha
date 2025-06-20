package xyz.demorgan.userservice.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import xyz.demorgan.userservice.service.Impl.UserServiceInternalImpl;
import xyz.demorgan.userservice.store.dto.*;

import java.util.UUID;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserControllerInternal {

    private final UserServiceInternalImpl userService;

    @GetMapping("{userId}")
    public ResponseEntity<UserProfileDTO> getUserProfile(@PathVariable UUID userId) {
        return ResponseEntity.ok(userService.getUserProfile(userId));
    }

    @PostMapping
    public ResponseEntity<UserToJWTDTO> createUser(@RequestBody @Valid UserCreateDTO dto) {
        return ResponseEntity.ok(userService.createUser(dto));
    }

    @PostMapping("/auth")
    public ResponseEntity<UserToJWTDTO> authenticateUser(@RequestBody @Valid UserAuthDTO dto) {
        return ResponseEntity.ok(userService.authenticateUser(dto));
    }

    @PatchMapping("/profile")
    public ResponseEntity<UserToJWTDTO> updateProfile(
            @RequestBody @Valid UserUpdateDPO dto) {
        return ResponseEntity.ok(userService.updateUserProfile(dto));
    }

    @PatchMapping("/security")
    public ResponseEntity<UserToJWTDTO> updateSecurity(
            @RequestBody @Valid UserSecurityUpdateDTO dto) {
        return ResponseEntity.ok(userService.updateUserSecurity(dto));
    }

    @DeleteMapping("/{userId}")
    public ResponseEntity<Void> deleteUser(@PathVariable UUID userId) {
        userService.deleteUser(userId);
        return ResponseEntity.noContent().build();
    }
}