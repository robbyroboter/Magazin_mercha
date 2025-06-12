package xyz.demorgan.userservice.controller.internal;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import xyz.demorgan.userservice.service.internal.Impl.UserServiceInternalImpl;
import xyz.demorgan.userservice.store.dto.Internal.*;
import xyz.demorgan.userservice.store.dto.UserProfileDTO;
import xyz.demorgan.userservice.store.dto.Internal.UserRoleDTO;

@RestController
@RequestMapping("/internal/users")
@RequiredArgsConstructor
public class UserControllerInternal {

    private final UserServiceInternalImpl userService;

    @PostMapping
    public ResponseEntity<UserProfileDTO> createUser(@RequestBody @Valid UserCreateDTO dto) {
        return ResponseEntity.ok(userService.createUser(dto));
    }

    @PostMapping("/auth")
    public ResponseEntity<UserProfileDTO> authenticateUser(@RequestBody @Valid UserAuthDTO dto) {
        return ResponseEntity.ok(userService.authenticateUser(dto));
    }

    @PatchMapping("/profile/{userId}")
    public ResponseEntity<UserProfileDTO> updateProfile(
            @PathVariable Integer userId,
            @RequestBody @Valid UserUpdateDPO dto) {
        return ResponseEntity.ok(userService.updateUserProfile(dto));
    }

    @PatchMapping("/security/{userId}")
    public ResponseEntity<UserRoleDTO> updateSecurity(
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