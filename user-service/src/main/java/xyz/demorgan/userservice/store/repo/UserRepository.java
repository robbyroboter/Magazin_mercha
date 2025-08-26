package xyz.demorgan.userservice.store.repo;

import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import xyz.demorgan.userservice.store.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID>, JpaSpecificationExecutor<User> {
    Optional<User> findByUsername(String username);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
}