package xyz.demorgan.paymentservice.store.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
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

    @Size(max = 18, message = "Номер телефона не может быть длинее 18 символов")
    String phone;

    @NotNull(message = "Необходимо указать адрес доставки")
    String deliveryAddress;

    @NotNull
    private UUID orderId;
}