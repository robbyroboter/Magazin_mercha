package xyz.demorgan.productservice.store.dto;

import lombok.Value;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO for {@link xyz.demorgan.productservice.store.entity.Price}
 */
@Value
public class PriceDto {
    UUID id;
    Double price;
    LocalDateTime date_from;
    LocalDateTime date_to;
    ProductDto product;
}