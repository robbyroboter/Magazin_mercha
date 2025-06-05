package xyz.demorgan.productservice;

import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface WarehouseMapper {
    Warehouse toEntity(WarehouseDto warehouseDto);

    WarehouseDto toWarehouseDto(Warehouse warehouse);

    Warehouse updateWithNull(WarehouseDto warehouseDto, @MappingTarget Warehouse warehouse);
}