package xyz.demorgan.productservice.store.dto;

import lombok.Value;

import java.util.UUID;

/**
 * DTO for {@link xyz.demorgan.productservice.store.entity.Order}
 */
@Value
public class OrderDto {
    UUID id;
    String code;
    ProductDto product;
    Double cost;
}