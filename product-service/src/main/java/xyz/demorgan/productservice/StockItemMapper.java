package xyz.demorgan.productservice;

import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING, uses = {ProductMapper.class, WarehouseMapper.class})
public interface StockItemMapper {
    StockItem toEntity(StockItemDto stockItemDto);

    StockItemDto toStockItemDto(StockItem stockItem);

    StockItem updateWithNull(StockItemDto stockItemDto, @MappingTarget StockItem stockItem);
}