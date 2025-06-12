package xyz.demorgan.userservice.store.dto.Internal;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserCreateDTO {

    @NotBlank(message = "Имя пользователя  не может быть пустым")
    @Size(min = 3, max = 50, message = "Длина имени пользователя должна быть от 3 до 50 символов")
    private String username;

    @NotBlank(message = "Пароль  не может быть пустым")
    @Size(min = 64, max = 64, message = "Неверный хеш")
    /* Если это SHA-256, я пока в душе не чаю что мы будем использовать */
    private String passwordHash;

    @Size(max = 100, message = "Имя не может быть длинее 100 символов")
    private String name;

    @Email(message = "Передан невалидный email")
    @NotBlank(message = "Email не может быть пустым")
    private String email;

    @Size(max = 18, message = "Номер телефона не может быть длинее 18 символов")
    private String phone;

    @NotNull(message = "Пользователю должна быть назначена роль")
    private Integer roleId;
}