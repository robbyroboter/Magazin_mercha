package xyz.demorgan.productservice.store.dto;

import lombok.Value;
import xyz.demorgan.productservice.store.entity.Price;

import java.time.LocalDateTime;

/**
 * DTO for {@link Price}
 */
@Value
public class PriceDto {
    Long id;
    Double price;
    LocalDateTime date_from;
    LocalDateTime date_to;
    ProductDto product;
}