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

    @GetMapping("/{id}")
    public ResponseEntity<UserProfileDTO> getUserProfile(@PathVariable Integer id) {
        User user = userService.getUserById(id);  // Сервис возвращает Entity
        UserProfileDTO dto = userMapper.toProfileDTO(user);  // Маппинг в DTO
        return ResponseEntity.ok(dto);
    }
}