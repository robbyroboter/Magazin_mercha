package xyz.demorgan.productservice.store.dto;

import lombok.Value;

import java.util.UUID;

/**
 * DTO for {@link xyz.demorgan.productservice.store.entity.Warehouse}
 */
@Value
public class WarehouseDto {
    UUID id;
    String address;
    Long maxCapacity;
}