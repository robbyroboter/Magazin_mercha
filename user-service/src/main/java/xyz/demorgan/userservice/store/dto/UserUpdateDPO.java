package xyz.demorgan.userservice.store.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Optional;
import java.util.UUID;

public record UserUpdateDPO(

        @NotNull UUID id,

        @Size(min = 3, max = 50, message = "Длина имени пользователя должна быть от 3 до 50 символов")
        Optional<String> username,

        @Size(max = 100, message = "Имя не может быть длинее 100 символов")
        Optional<String> name,

        @Email(message = "Передан невалидный email")
        Optional<String> email,

        @Size(max = 18, message = "Номер телефона не может быть длинее 18 символов")
        Optional<String> phone
) {}