package xyz.demorgan.userservice.controller.api;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import xyz.demorgan.userservice.service.api.UserServiceApi;
import xyz.demorgan.userservice.store.dto.UserProfileDTO;
import xyz.demorgan.userservice.store.entity.User;
import xyz.demorgan.userservice.store.mapper.UserMapper;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserControllerApi {
    private final UserServiceApi userService;
    private final UserMapper userMapper;

    @GetMapping("/{userId}")
    public ResponseEntity<UserProfileDTO> getUserProfile(@PathVariable Integer userId) {
        User user = userService.getUserById(userId);
        UserProfileDTO dto = userMapper.toProfileDTO(user);
        return ResponseEntity.ok(dto);
    }
}