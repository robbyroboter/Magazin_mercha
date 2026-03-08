package xyz.demorgan.reportservice.dto;

import java.util.UUID;

public record StockItemDto(
        UUID productId,
        Long quantity,
        ProductDto product
) {
}
