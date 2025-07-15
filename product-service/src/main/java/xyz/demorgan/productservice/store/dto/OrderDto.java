package xyz.demorgan.productservice.store.dto;

import lombok.Value;

import java.util.UUID;

/**
 * DTO for {@link xyz.demorgan.productservice.store.entity.Order}
 */
@Value
public class OrderDto {
    UUID id;
    String phone;
    String email;
    String deliveryAddress;
    String code;
    ProductDto product;
    Double cost;
}