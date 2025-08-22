package xyz.demorgan.productservice.store.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;

@Getter
public class ParsingDTO {

    @NotBlank(message = "Запрос не может быть пустым")
    @Size(min = 2, max = 50, message = "Длина запроса может быть от 2 до 50 символов")
    String search;

    @NotBlank(message = "Количество не может быть пустым")
    @Size(max = 100, message = "Количество не может быть больше 100")
    Long count;

    @NotNull(message = "Укажите удалять ли товары")
    Boolean clean;

    @NotNull(message = "Укажите парсить ли склады")
    Boolean Warehouse;
}
