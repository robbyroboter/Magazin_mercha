package xyz.demorgan.userservice.controller.internal;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import xyz.demorgan.userservice.store.entity.Role;
import xyz.demorgan.userservice.service.internal.RoleService;
import xyz.demorgan.userservice.store.mapper.UserMapper;

import java.util.List;

@RestController
@RequestMapping("/internal/roles")
@RequiredArgsConstructor
public class RoleController {
    private final RoleService roleService;
    private final UserMapper userMapper;

    @GetMapping
    public ResponseEntity<List<Role>> getAllRoles() {
        List<Role> roles = roleService.getAllRoles();
        return ResponseEntity.ok(roles);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Role> getRoleById(@PathVariable Long id) {
        Role role = roleService.getRoleById(Math.toIntExact(id));
        return ResponseEntity.ok(role);
    }
}