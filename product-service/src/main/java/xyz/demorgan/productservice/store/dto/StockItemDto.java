package xyz.demorgan.productservice.store.dto;

import lombok.Value;
import xyz.demorgan.productservice.store.entity.StockItem;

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