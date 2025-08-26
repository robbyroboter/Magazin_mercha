package xyz.demorgan.userservice.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import xyz.demorgan.userservice.store.dto.*;
import xyz.demorgan.userservice.store.entity.*;
import xyz.demorgan.userservice.store.filter.UserFilter;
import xyz.demorgan.userservice.store.mapper.UserMapper;
import xyz.demorgan.userservice.store.repo.*;

import java.util.*;

@Service
@RequiredArgsConstructor
public class UserServiceApiImpl implements UserServiceApi {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final UserServiceTool userServiceTool;

    public Page<UserProfileDTO> getAll(UserFilter filter, Pageable pageable) {
        Specification<User> spec = filter.toSpecification();
        Page<User> products = userRepository.findAll(spec, pageable);
        return products.map(userMapper::toProfileDTO);
    }

    @Override
    public UserProfileDTO getUserProfile(UUID userId) {
        User user = userServiceTool.getUserById(userId);
        return userMapper.toProfileDTO(user);
    }

    @Transactional
    public UserToJWTDTO updateUserProfile(UUID userId, UserUpdateDPO dto) {
        User user = userServiceTool.getUserById(userId);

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
    public UserToJWTDTO updatePassword(UUID userId, UserPasswordUpdateDTO dto) {
        User user = userServiceTool.getUserById(userId);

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
    public UserToJWTDTO updateUserSecurity(UUID userId, UserSecurityUpdateDTO dto) {
        User user = userServiceTool.getUserById(userId);

        User updatedUser = user.toBuilder()
                .roles(dto.roleNames()
                        .map(userServiceTool::resolveRoles)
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

    @Transactional
    public void deleteMany(List<UUID> ids) {
        userRepository.deleteAllById(ids);
    }
}
