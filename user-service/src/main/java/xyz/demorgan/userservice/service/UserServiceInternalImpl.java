package xyz.demorgan.userservice.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import xyz.demorgan.userservice.store.dto.*;
import xyz.demorgan.userservice.store.entity.*;
import xyz.demorgan.userservice.store.mapper.UserMapper;
import xyz.demorgan.userservice.store.repo.*;

import java.util.*;

@Service
@RequiredArgsConstructor
public class UserServiceInternalImpl implements UserServiceInternal {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final UserServiceTool userServiceTool;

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
                .roles(userServiceTool.resolveRoles(dto.getRoleNames()))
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


}