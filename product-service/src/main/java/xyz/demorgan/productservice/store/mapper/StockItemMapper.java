package xyz.demorgan.productservice.store.mapper;

import org.mapstruct.*;
import xyz.demorgan.productservice.store.dto.StockItemDto;
import xyz.demorgan.productservice.store.entity.StockItem;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING, uses = {ProductMapper.class, WarehouseMapper.class})
public interface StockItemMapper {
    @Mapping(target = "id", expression = "java(new StockItemId(dto.getProductId(), dto.getWarehouseId()))")
    StockItem toEntity(StockItemDto dto);

    @Mapping(target = "productId", source = "id.productId")
    @Mapping(target = "warehouseId", source = "id.warehouseId")
    StockItemDto toStockItemDto(StockItem stockItem);

    void updateWithNull(StockItemDto dto, @MappingTarget StockItem stockItem);
}