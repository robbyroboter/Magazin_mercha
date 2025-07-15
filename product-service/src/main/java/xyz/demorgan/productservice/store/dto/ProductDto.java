package xyz.demorgan.productservice.store.dto;

import lombok.Value;

import java.util.List;
import java.util.UUID;

/**
 * DTO for {@link xyz.demorgan.productservice.store.entity.Product}
 */
@Value
public class ProductDto {
    UUID id;
    String category;
    Long code;
    String name;
    Double price;
    List<String> photo;
    String description;
}