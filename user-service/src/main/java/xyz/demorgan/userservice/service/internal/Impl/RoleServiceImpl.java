package xyz.demorgan.userservice.service.internal.Impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import xyz.demorgan.userservice.store.dto.Internal.UserRoleDTO;
import xyz.demorgan.userservice.store.entity.User;
import xyz.demorgan.userservice.store.mapper.UserMapper;
import xyz.demorgan.userservice.store.repo.UserRepository;
import xyz.demorgan.userservice.service.internal.RoleService;

import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class RoleServiceImpl implements RoleService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Override
    public UserRoleDTO getUserRoles(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new NoSuchElementException("Пользователь " + username + " не найден"));
        return userMapper.toRoleDTO(user);
    }
}