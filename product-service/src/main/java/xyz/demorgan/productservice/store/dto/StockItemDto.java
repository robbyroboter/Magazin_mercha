package xyz.demorgan.productservice.store.dto;

import lombok.Value;

import java.util.UUID;

/**
 * DTO for {@link xyz.demorgan.productservice.store.entity.StockItem}
 */
@Value
public class StockItemDto {
    UUID productId;
    UUID warehouseId;
    ProductDto product;
    WarehouseDto warehouse;
    Long quantity;
}