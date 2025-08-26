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
import org.springframework.web.bind.annotation.*;
import xyz.demorgan.userservice.service.UserServiceApi;
import xyz.demorgan.userservice.service.UserServiceApiResetPass;
import xyz.demorgan.userservice.store.dto.*;
import xyz.demorgan.userservice.store.filter.UserFilter;
import xyz.demorgan.userservice.store.repo.UserRepository;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class UserControllerApiAdmin {

    private final UserServiceApi userServiceApi;
    private final UserServiceApiResetPass userServiceApiResetPass;
    private final UserRepository userRepository;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PagedModel<UserProfileDTO>> getAll(@ParameterObject @ModelAttribute UserFilter filter, @ParameterObject Pageable pageable) {
        Page<UserProfileDTO> UserProfileDTOs = userServiceApi.getAll(filter, pageable);
        return ResponseEntity.ok(new PagedModel<>(UserProfileDTOs));
    }

    @GetMapping("/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserProfileDTO> getUserProfile(@PathVariable UUID userId) {
        return ResponseEntity.ok(userServiceApi.getUserProfile(userId));
    }

    @PatchMapping("/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserProfileDTO> updateProfile(@PathVariable UUID userId,
                                                      @RequestBody @Valid UserUpdateDPO dto) {
        return ResponseEntity.ok(userServiceApi.updateUserProfile(userId, dto));
    }

    @PatchMapping("/pass/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserProfileDTO> updatePassword(@PathVariable UUID userId) {
        return ResponseEntity.ok(userServiceApiResetPass.updatePassword(userId));
    }

    @PatchMapping("/update-role/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserProfileDTO> updateUserSecurity(@PathVariable UUID userId,
            @RequestBody @Valid UserSecurityUpdateDTO dto) {
        return ResponseEntity.ok(userServiceApi.updateUserSecurity(userId, dto));
    }

    @DeleteMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteMany(@RequestParam @NotEmpty List<UUID> ids) {
        userServiceApi.deleteMany(ids);
        return ResponseEntity.noContent().build();
    }
}
