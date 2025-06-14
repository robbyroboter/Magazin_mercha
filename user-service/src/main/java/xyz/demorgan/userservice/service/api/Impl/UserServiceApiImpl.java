package xyz.demorgan.userservice.service.api.Impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import xyz.demorgan.userservice.store.entity.User;
import xyz.demorgan.userservice.store.repo.UserRepository;
import xyz.demorgan.userservice.service.api.UserServiceApi;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserServiceApiImpl implements UserServiceApi {

    private final UserRepository userRepository;

    @Override
    public User getUserById(Integer userId) {
        if (userId == null) {
            throw new IllegalArgumentException("ID пользователя не может быть null");
        }
        return userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"));
    }

    @Override
    public User getUserByUsername(String username) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Логин не может быть null");
        }
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"));
    }

}