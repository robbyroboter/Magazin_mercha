package xyz.demorgan.productservice;

import lombok.Value;

/**
 * DTO for {@link Product}
 */
@Value
public class ProductDto {
    Long id;
    Long code;
    String name;
    Double price;
    String photo;
    String description;
}