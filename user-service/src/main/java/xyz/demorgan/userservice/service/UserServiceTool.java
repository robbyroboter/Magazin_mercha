package xyz.demorgan.userservice.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import xyz.demorgan.userservice.store.entity.Role;
import xyz.demorgan.userservice.store.entity.User;
import xyz.demorgan.userservice.store.repo.RoleRepository;
import xyz.demorgan.userservice.store.repo.UserRepository;

import java.util.NoSuchElementException;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserServiceTool {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;

    protected User getUserById(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Пользователь не найден"));
    }

    protected Set<Role> resolveRoles(Set<String> roleNames) {
        return roleNames.stream()
                .map(name -> roleRepository.findByName(name)
                        .orElseThrow(() -> new NoSuchElementException("Роли '" + roleNames + "' не найдены")))
                .collect(Collectors.toSet());
    }
}
