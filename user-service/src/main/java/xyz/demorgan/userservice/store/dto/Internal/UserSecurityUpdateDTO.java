package xyz.demorgan.userservice.store.dto.Internal;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Optional;

public record UserSecurityUpdateDTO(

        @NotNull
        Integer userId,

        @Size(min = 64, max = 64, message = "Неверный хеш пароля")
        Optional<String> newPassword,

        Optional<Integer> newRoleId
) {}