package xyz.demorgan.userservice.store.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public record UserSecurityUpdateDTO(

        @NotNull
        Optional<UUID> userId,

        @NotNull(message = "Пользователю должна быть назначена роль")
        @Size(min = 1)
        Optional<Set<@NotBlank String>> roleNames // {"ROLE_ADMIN", "ROLE_EDITOR"}
) {}