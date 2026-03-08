package xyz.demorgan.reportservice.dto;

import java.util.UUID;

public record OrderItemDto(
        UUID productId,
        Integer quantity
) {
}
