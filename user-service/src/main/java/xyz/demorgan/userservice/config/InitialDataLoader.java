package xyz.demorgan.userservice.config;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import xyz.demorgan.userservice.store.entity.Role;
import xyz.demorgan.userservice.store.repo.RoleRepository;

@Component
@RequiredArgsConstructor
public class InitialDataLoader implements ApplicationRunner {
    private final RoleRepository roleRepository;

    @Override
    public void run(ApplicationArguments args) {
        if (!roleRepository.existsByName("ADMIN")) {
            Role adminRole = Role.builder()
                    .name("ADMIN")
                    .build();
            roleRepository.save(adminRole);
        }

        if (!roleRepository.existsByName("EDITOR")) {
            Role editorRole = Role.builder()
                    .name("EDITOR")
                    .build();
            roleRepository.save(editorRole);
        }
    }
}