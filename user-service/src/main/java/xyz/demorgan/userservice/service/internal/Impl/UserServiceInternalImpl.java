package xyz.demorgan.userservice.service.internal.Impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import xyz.demorgan.userservice.store.dto.Internal.*;
import xyz.demorgan.userservice.store.dto.UserProfileDTO;
import xyz.demorgan.userservice.store.entity.Role;
import xyz.demorgan.userservice.store.entity.User;
import xyz.demorgan.userservice.store.mapper.UserMapper;
import xyz.demorgan.userservice.store.repo.RoleRepository;
import xyz.demorgan.userservice.store.repo.UserRepository;

import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class UserServiceInternalImpl {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserMapper userMapper;

    @Transactional
    public UserProfileDTO createUser(UserCreateDTO dto) {
        if (userRepository.existsByUsername(dto.getUsername())) {
            throw new IllegalArgumentException("Имя пользователя уже занято");
        }
        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new IllegalArgumentException("Email уже зарегистрирован");
        }

        User user = userMapper.toEntityFromCreateDTO(dto);
        User savedUser = userRepository.save(user);
        return userMapper.toProfileDTO(savedUser);
    }

    @Transactional(readOnly = true)
    public UserProfileDTO authenticateUser(UserAuthDTO dto) {
        User user = userRepository.findByUsername(dto.getUsername())
                .filter(u -> u.getPasswordHash().equals(dto.getPasswordHash()))
                .orElseThrow(() -> new NoSuchElementException("Неверный логин или пароль"));
        return userMapper.toProfileDTO(user);
    }

    @Transactional
    public UserProfileDTO updateUserProfile(UserUpdateDPO dto) {
        User user = userRepository.findById(dto.id())
                .orElseThrow(() -> new NoSuchElementException("Пользователь не найден"));

        User.UserBuilder builder = user.toBuilder();
        dto.username().ifPresent(builder::username);
        dto.name().ifPresent(builder::name);
        dto.email().ifPresent(email -> {
            if (!email.equals(user.getEmail()) && userRepository.existsByEmail(email)) {
                throw new IllegalArgumentException("Email уже зарегистрирован");
            }
            builder.email(email);
        });
        dto.phone().ifPresent(builder::phone);

        User updatedUser = userRepository.save(builder.build());
        return userMapper.toProfileDTO(updatedUser);
    }

    @Transactional
    public UserRoleDTO updateUserSecurity(UserSecurityUpdateDTO dto) {
        if (dto.newPassword().isEmpty() && dto.newRoleId().isEmpty()) {
            throw new IllegalArgumentException("Не указаны данные для обновления");
        }

        User user = userRepository.findById(dto.userId())
                .orElseThrow(() -> new NoSuchElementException("Пользователь не найден"));

        User.UserBuilder builder = user.toBuilder();
        dto.newPassword().ifPresent(builder::passwordHash);
        dto.newRoleId().ifPresent(roleId -> {
            Role newRole = roleRepository.findById(roleId.longValue())
                    .orElseThrow(() -> new NoSuchElementException("Роль не найдена"));
            builder.role(newRole);
        });

        User updatedUser = userRepository.save(builder.build());
        return userMapper.toRoleDTO(updatedUser);
    }

    @Transactional
    public void deleteUser(Integer userId) {
        if (!userRepository.existsById(userId)) {
            throw new NoSuchElementException("Пользователь не найден");
        }
        userRepository.deleteById(userId);
    }
}