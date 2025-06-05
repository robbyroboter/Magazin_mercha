package xyz.demorgan.productservice.store.dto;

import lombok.Value;
import xyz.demorgan.productservice.store.entity.Order;

/**
 * DTO for {@link Order}
 */
@Value
public class OrderDto {
    Long id;
    String code;
    ProductDto product;
    Double cost;
}