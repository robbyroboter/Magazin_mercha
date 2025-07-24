package xyz.demorgan.productservice.store.mapper;

import org.mapstruct.*;
import xyz.demorgan.productservice.store.dto.OrderCreateDto;
import xyz.demorgan.productservice.store.dto.OrderDto;
import xyz.demorgan.productservice.store.entity.Order;

@Mapper(
        componentModel = MappingConstants.ComponentModel.SPRING,
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        uses = {OrderItemMapper.class}
)
public interface OrderMapper {
    @Mapping(source = "items", target = "items")
    OrderDto toOrderDto(Order order);
    void updateOrderFromDto(OrderDto dto, @MappingTarget Order order);
}