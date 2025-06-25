package xyz.demorgan.paymentservice.store.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderDto {
    @Email(message = "Передан невалидный email")
    @NotBlank(message = "Email не может быть пуст")
    private String email;
    @NotNull
    private UUID orderId;
}
