package xyz.demorgan.userservice.service.Impl;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import xyz.demorgan.userservice.service.UserServiceInternal;
import xyz.demorgan.userservice.store.dto.*;
import xyz.demorgan.userservice.store.entity.*;
import xyz.demorgan.userservice.store.mapper.UserMapper;
import xyz.demorgan.userservice.store.repo.*;

import java.util.NoSuchElementException;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserServiceInternalImpl implements UserServiceInternal {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public UserProfileDTO getUserProfile(UUID userId) {
        User user = getUserById(userId);
        return userMapper.toProfileDTO(user);
    }

    @Transactional
    public UserToJWTDTO createUser(UserCreateDTO dto) {

        if (userRepository.existsByUsername(dto.getUsername())) {
            throw new IllegalArgumentException("Имя пользователя уже занято");
        }
        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new IllegalArgumentException("Email уже зарегистрирован");
        }

        User user = userMapper.toEntityFromCreateDTO(dto)
                .toBuilder()
                .roles(resolveRoles(dto.getRoleNames()))
                .build();

        return userMapper.toJWTDTO(userRepository.save(user));
    }

    @Transactional(readOnly = true)
    public UserToJWTDTO authenticateUser(UserAuthDTO dto) {
        User user = userRepository.findByUsername(dto.getUsername())
                .filter(u -> passwordEncoder.matches(dto.getPassword(), u.getPassword()))
                .orElseThrow(() -> new NoSuchElementException("Неверный логин или пароль"));
        return userMapper.toJWTDTO(user);
    }

    @Transactional
    public UserToJWTDTO updateUserProfile(UserUpdateDPO dto) {
        User user = getUserById(dto.id());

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
        return userMapper.toJWTDTO(updatedUser);
    }

    @Transactional
    public UserToJWTDTO updateUserSecurity(UserSecurityUpdateDTO dto) {
        if (dto.newPassword().isEmpty() && dto.newRoleNames().isEmpty()) {
            throw new IllegalArgumentException("Не указаны данные для обновления");
        }

        User user = getUserById(dto.userId());

        User.UserBuilder builder = user.toBuilder();
        dto.newPassword().ifPresent(builder::password);
        dto.newRoleNames().ifPresent(roles ->
                builder.roles(resolveRoles(roles)));

        User updatedUser = userRepository.save(builder.build());
        return userMapper.toJWTDTO(updatedUser);
    }

    @Transactional
    public void deleteUser(UUID userId) {
        if (!userRepository.existsById(userId)) {
            throw new NoSuchElementException("Пользователь не найден");
        }
        userRepository.deleteById(userId);
    }


    private User getUserById(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Пользователь не найден"));
    }


    private Set<Role> resolveRoles(Set<String> roleNames) {
        return roleNames.stream()
                .map(name -> roleRepository.findByName(name)
                        .orElseThrow(() -> new NoSuchElementException("Роли '" + roleNames + "' не найдены")))
                .collect(Collectors.toSet());
    }
}