package xyz.demorgan.productservice;

import lombok.Value;

/**
 * DTO for {@link Warehouse}
 */
@Value
public class WarehouseDto {
    Long id;
    String address;
    Long maxCapacity;
}