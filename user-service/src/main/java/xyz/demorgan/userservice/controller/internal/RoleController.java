package xyz.demorgan.userservice.controller.internal;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import xyz.demorgan.userservice.store.dto.Internal.UserRoleDTO;
import xyz.demorgan.userservice.service.internal.RoleService;

@RestController
@RequestMapping("/internal/roles")
@RequiredArgsConstructor
public class RoleController {
    private final RoleService roleService;

    @GetMapping("/user/{username}")
    public ResponseEntity<UserRoleDTO> getUserRoles(@PathVariable String username) {
        return ResponseEntity.ok(roleService.getUserRoles(username));
    }
}