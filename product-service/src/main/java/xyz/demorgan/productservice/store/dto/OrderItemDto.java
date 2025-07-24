package xyz.demorgan.productservice.store.dto;

import lombok.Value;

import java.util.UUID;

@Value
public class OrderItemDto {
    UUID productId;
    Integer quantity;
}
