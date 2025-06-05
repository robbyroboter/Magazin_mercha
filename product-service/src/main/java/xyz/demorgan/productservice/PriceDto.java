package xyz.demorgan.productservice;

import lombok.Value;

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