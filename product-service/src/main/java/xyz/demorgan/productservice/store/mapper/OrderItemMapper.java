package xyz.demorgan.productservice.store.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import xyz.demorgan.productservice.store.dto.OrderItemDto;
import xyz.demorgan.productservice.store.entity.OrderItem;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface OrderItemMapper {

    @Mapping(source = "product.id", target = "productId")
    OrderItemDto toDto(OrderItem item);
}
