package xyz.demorgan.userservice.store.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public record UserSecurityUpdateDTO(

        @NotNull
        UUID userId,

        Optional<String> newPassword,

        Optional<Set<@NotBlank String>> newRoleNames
) {}