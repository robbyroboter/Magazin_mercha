package xyz.demorgan.paymentservice.store.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import xyz.demorgan.paymentservice.store.entity.Receipt;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO for {@link Receipt}
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ReceiptDto {
    private UUID id;
    private LocalDateTime orderDate;
    @Email(message = "Передан невалидный email")
    @NotBlank(message = "Email не может быть пуст")
    private String email;
    @NotNull
    private UUID orderId;
}