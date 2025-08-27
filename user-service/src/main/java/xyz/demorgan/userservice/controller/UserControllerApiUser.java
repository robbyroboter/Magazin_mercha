package xyz.demorgan.userservice.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import xyz.demorgan.userservice.service.UserServiceApi;
import xyz.demorgan.userservice.store.dto.*;
import xyz.demorgan.userservice.store.repo.UserRepository;

import java.util.NoSuchElementException;
import java.util.UUID;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserControllerApiUser {

    private final UserServiceApi userServiceApi;
    private final UserRepository userRepository;

    @GetMapping("/my")
    public ResponseEntity<UserProfileDTO> getUserProfile(Authentication authentication) {
        UUID userId = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new NoSuchElementException("Пользователь не найден")).getId();

        return ResponseEntity.ok(userServiceApi.getUserProfile(userId));
    }

    @PatchMapping("/my")
    public ResponseEntity<UserProfileDTO> updateProfile(
            Authentication authentication,
            @RequestBody @Valid UserUpdateDPO dto) {
        UUID userId = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new NoSuchElementException("Пользователь не найден")).getId();

        return ResponseEntity.ok(userServiceApi.updateUserProfile(userId, dto));
    }

    @PatchMapping("/pass/my")
    public ResponseEntity<Void> updatePassword(
            Authentication authentication,
            @RequestBody @Valid UserPasswordUpdateDTO dto) {
        UUID userId = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new NoSuchElementException("Пользователь не найден")).getId();

        userServiceApi.updatePassword(userId, dto);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/my")
    public ResponseEntity<Void> deleteUser(Authentication authentication) {
        UUID userId = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new NoSuchElementException("Пользователь не найден")).getId();

        userServiceApi.deleteUser(userId);
        return ResponseEntity.noContent().build();
    }
}
