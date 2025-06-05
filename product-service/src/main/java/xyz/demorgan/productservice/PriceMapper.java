package xyz.demorgan.productservice;

import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING, uses = {ProductMapper.class})
public interface PriceMapper {
    Price toEntity(PriceDto priceDto);

    PriceDto toPriceDto(Price price);

    Price updateWithNull(PriceDto priceDto, @MappingTarget Price price);
}