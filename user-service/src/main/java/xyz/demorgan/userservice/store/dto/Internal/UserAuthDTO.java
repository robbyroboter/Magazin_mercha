package xyz.demorgan.userservice.store.dto.Internal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserAuthDTO {

    @NotBlank(message = "Имя пользователя  не может быть пустым")
    @Size(min = 3, max = 50, message = "Длина имени пользователя должна быть от 3 до 50 символов")
    private String username;

    @NotBlank(message = "Пароль  не может быть пустым")
    private String passwordHash;

}