package xyz.demorgan.userservice.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import xyz.demorgan.userservice.service.Impl.UserServiceInternalImpl;
import xyz.demorgan.userservice.store.dto.*;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserControllerInternal {

    private final UserServiceInternalImpl userService;

    @GetMapping("{userId}")
    public ResponseEntity<UserProfileDTO> getUserProfile(@PathVariable Integer userId) {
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

    @PatchMapping("/profile/{userId}")
    public ResponseEntity<UserToJWTDTO> updateProfile(
            @PathVariable Integer userId,
            @RequestBody @Valid UserUpdateDPO dto) {
        return ResponseEntity.ok(userService.updateUserProfile(dto));
    }

    @PatchMapping("/security/{userId}")
    public ResponseEntity<UserToJWTDTO> updateSecurity(
            @PathVariable Integer userId,
            @RequestBody @Valid UserSecurityUpdateDTO dto) {
        return ResponseEntity.ok(userService.updateUserSecurity(dto));
    }

    @DeleteMapping("/{userId}")
    public ResponseEntity<Void> deleteUser(@PathVariable Integer userId) {
        userService.deleteUser(userId);
        return ResponseEntity.noContent().build();
    }
}