package xyz.demorgan.productservice.store.dto;

import lombok.Value;

import java.util.List;
import java.util.UUID;

/**
 * DTO for {@link xyz.demorgan.productservice.store.entity.Order}
 */
@Value
public class OrderDto {
    UUID id;
    String code;
    List<ProductDto> products;
    Double cost;
}