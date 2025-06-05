package xyz.demorgan.productservice.store.dto;

import lombok.Value;
import xyz.demorgan.productservice.store.entity.Warehouse;

/**
 * DTO for {@link Warehouse}
 */
@Value
public class WarehouseDto {
    Long id;
    String address;
    Long maxCapacity;
}