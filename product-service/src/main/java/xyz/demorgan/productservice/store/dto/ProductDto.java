package xyz.demorgan.productservice.store.dto;

import lombok.Value;
import xyz.demorgan.productservice.store.entity.Product;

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