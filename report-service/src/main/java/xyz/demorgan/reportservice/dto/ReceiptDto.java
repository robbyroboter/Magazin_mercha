package xyz.demorgan.reportservice.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record ReceiptDto(
        UUID id,
        LocalDateTime orderDate,
        UUID orderId
) {
}
