package xyz.demorgan.userservice.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import xyz.demorgan.userservice.service.UserServiceApi;
import xyz.demorgan.userservice.service.ResetPassUserService;
import xyz.demorgan.userservice.store.dto.*;
import xyz.demorgan.userservice.store.filter.UserFilter;
import xyz.demorgan.userservice.store.repo.UserRepository;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserControllerApi {

    private final UserServiceApi userServiceApi;
    private final ResetPassUserService resetPassUserService;
    private final UserRepository userRepository;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PagedModel<UserProfileDTO>> getAll(@ParameterObject @ModelAttribute UserFilter filter, @ParameterObject Pageable pageable) {
        Page<UserProfileDTO> UserProfileDTOs = userServiceApi.getAll(filter, pageable);
        return ResponseEntity.ok(new PagedModel<>(UserProfileDTOs));
    }

    @GetMapping("/my")
    public ResponseEntity<UserProfileDTO> getUserProfile(Authentication authentication) {
        UUID userId = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new NoSuchElementException("Пользователь не найден")).getId();

        return ResponseEntity.ok(userServiceApi.getUserProfile(userId));
    }

    @GetMapping("/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserProfileDTO> getUserProfile(@PathVariable UUID userId) {
        return ResponseEntity.ok(userServiceApi.getUserProfile(userId));
    }

    @PatchMapping("/my")
    public ResponseEntity<UserToJWTDTO> updateProfile(
            Authentication authentication,
            @RequestBody @Valid UserUpdateDPO dto) {
        UUID userId = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new NoSuchElementException("Пользователь не найден")).getId();

        return ResponseEntity.ok(userServiceApi.updateUserProfile(userId, dto));
    }

    @PatchMapping("/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserToJWTDTO> updateProfile(@PathVariable UUID userId,
                                                      @RequestBody @Valid UserUpdateDPO dto) {
        return ResponseEntity.ok(userServiceApi.updateUserProfile(userId, dto));
    }

    @PatchMapping("/pass/my")
    public ResponseEntity<UserToJWTDTO> updatePassword(
            Authentication authentication,
            @RequestBody @Valid UserPasswordUpdateDTO dto) {
        UUID userId = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new NoSuchElementException("Пользователь не найден")).getId();

        return ResponseEntity.ok(userServiceApi.updatePassword(userId, dto));
    }

    @PatchMapping("/pass/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserToJWTDTO> updatePassword(@PathVariable UUID userId) {
        return ResponseEntity.ok(resetPassUserService.updatePassword(userId));
    }

    @PatchMapping("/update-role/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserToJWTDTO> updateUserSecurity(@PathVariable UUID userId,
            @RequestBody @Valid UserSecurityUpdateDTO dto) {
        return ResponseEntity.ok(userServiceApi.updateUserSecurity(userId, dto));
    }

    @DeleteMapping("/my")
    public ResponseEntity<Void> deleteUser(Authentication authentication) {
        UUID userId = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new NoSuchElementException("Пользователь не найден")).getId();

        userServiceApi.deleteUser(userId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteMany(@RequestParam @NotEmpty List<UUID> ids) {
        userServiceApi.deleteMany(ids);
        return ResponseEntity.noContent().build();
    }
}
