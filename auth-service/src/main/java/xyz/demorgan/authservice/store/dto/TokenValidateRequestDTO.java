package xyz.demorgan.authservice.store.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TokenValidateRequestDTO {
    @NotBlank(message = "Токен должен быть представлен")
    private String token;
}