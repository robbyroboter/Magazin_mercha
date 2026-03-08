package xyz.demorgan.reportservice.dto;

import java.util.List;
import java.util.UUID;

public record OrderDto(
        UUID id,
        String code,
        List<OrderItemDto> items,
        Double cost
) {
}
