package xyz.demorgan.productservice;

import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING, uses = {ProductMapper.class})
public interface OrderMapper {
    Order toEntity(OrderDto orderDto);

    OrderDto toOrderDto(Order order);

    Order updateWithNull(OrderDto orderDto, @MappingTarget Order order);
}