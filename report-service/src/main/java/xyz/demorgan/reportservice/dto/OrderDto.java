package xyz.demorgan.reportservice.dto;

import java.util.UUID;

public record OrderDto(
        UUID id,
        String code,
        Double cost
) {
}
