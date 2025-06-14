package xyz.demorgan.userservice.store.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import xyz.demorgan.userservice.store.entity.Role;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByName(String name);
    boolean existsByName(String name);
}