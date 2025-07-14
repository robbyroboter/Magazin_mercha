package xyz.demorgan.userservice.service.Impl;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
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
        User user = getCurrentUser();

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
    public UserToJWTDTO updatePassword(UserPasswordUpdateDTO dto) {
        User user = getCurrentUser();

        if (dto.oldPassword().isEmpty() || !passwordEncoder.matches(dto.oldPassword().get(), user.getPassword())) {
            throw new IllegalArgumentException("Пароль неверный");
        }

        User updatedUser = user.toBuilder()
                .password(passwordEncoder.encode(dto.newPassword()
                        .orElseThrow(() -> new IllegalArgumentException("Не получен пароль"))))
                .build();

        updatedUser = userRepository.save(updatedUser);

        return userMapper.toJWTDTO(updatedUser);
    }

    @Transactional
    public UserToJWTDTO updateUserSecurity(UserSecurityUpdateDTO dto) {
        User user = getUserById(dto.userId()
                .orElseThrow(() -> new IllegalArgumentException("Не получен ID пользователя")));

        if (dto.roleNames().isPresent()) {
            if (!currentUserIsAdmin()) {
                throw new AccessDeniedException("Вы не админ");
            }
        }

        User updatedUser = user.toBuilder()
                .roles(dto.roleNames()
                        .map(this::resolveRoles)
                        .orElse(user.getRoles()))
                .build();

        updatedUser = userRepository.save(updatedUser);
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

    private boolean currentUserIsAdmin() {
        return SecurityContextHolder.getContext().getAuthentication().getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN"));
    }

    private User getCurrentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new NoSuchElementException("Пользователь не найден"));
    }
}