package xyz.demorgan.productservice.store.dto;

import lombok.Value;

import java.util.UUID;

/**
 * DTO for {@link xyz.demorgan.productservice.store.entity.Product}
 */
@Value
public class ProductDto {
    UUID id;
    Long code;
    String name;
    Double price;
    String photo;
    String description;
}