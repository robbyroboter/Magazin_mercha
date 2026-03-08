package xyz.demorgan.reportservice.dto;

import java.util.UUID;

public record ProductDto(
        UUID id,
        String category,
        Long code,
        String name,
        Double price
) {
}
