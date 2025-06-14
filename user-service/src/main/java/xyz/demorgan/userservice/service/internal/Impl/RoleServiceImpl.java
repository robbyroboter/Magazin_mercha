package xyz.demorgan.userservice.service.internal.Impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import xyz.demorgan.userservice.store.entity.Role;
import xyz.demorgan.userservice.store.repo.RoleRepository;
import xyz.demorgan.userservice.service.internal.RoleService;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RoleServiceImpl implements RoleService {

    private final RoleRepository roleRepository;

    @Override
    public List<Role> getAllRoles() {
        return roleRepository.findAll();
    }

    @Override
    public Role getRoleById(Integer id) {
        return roleRepository.findById(Long.valueOf(id))
                .orElseThrow(() -> new IllegalArgumentException("Роль не найдена"));
    }

}