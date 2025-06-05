package xyz.demorgan.productservice;

import lombok.Value;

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