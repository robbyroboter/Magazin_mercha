package xyz.demorgan.productservice;

import lombok.Value;

/**
 * DTO for {@link StockItem}
 */
@Value
public class StockItemDto {
    Long id;
    ProductDto product;
    WarehouseDto warehouse;
    Long quantity;
}