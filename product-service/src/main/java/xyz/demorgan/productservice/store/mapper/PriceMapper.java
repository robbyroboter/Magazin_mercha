package xyz.demorgan.productservice.store.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;
import xyz.demorgan.productservice.store.dto.PriceDto;
import xyz.demorgan.productservice.store.entity.Price;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING, uses = {ProductMapper.class})
public interface PriceMapper {
    Price toEntity(PriceDto priceDto);

    PriceDto toPriceDto(Price price);

    Price updateWithNull(PriceDto priceDto, @MappingTarget Price price);
}