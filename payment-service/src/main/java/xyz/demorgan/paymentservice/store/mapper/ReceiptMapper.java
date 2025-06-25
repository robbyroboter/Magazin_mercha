package xyz.demorgan.paymentservice.store.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;
import xyz.demorgan.paymentservice.store.dto.OrderDto;
import xyz.demorgan.paymentservice.store.dto.ReceiptDto;
import xyz.demorgan.paymentservice.store.entity.Receipt;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface ReceiptMapper {
    Receipt toEntity(ReceiptDto receiptDto);

    ReceiptDto toReceiptDto(Receipt receipt);

    Receipt toEntityFromOrder(OrderDto orderDto, @MappingTarget Receipt receipt);
}