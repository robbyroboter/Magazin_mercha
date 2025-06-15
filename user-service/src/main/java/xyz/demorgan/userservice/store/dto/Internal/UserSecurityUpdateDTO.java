package xyz.demorgan.userservice.store.dto.Internal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.Optional;
import java.util.Set;

public record UserSecurityUpdateDTO(

        @NotNull
        Integer userId,

        Optional<String> newPassword,

        Optional<Set<@NotBlank String>> newRoleNames
) {}