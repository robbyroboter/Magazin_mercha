package xyz.demorgan.productservice.store.dto;

import lombok.Value;

import java.util.List;

@Value
public class OrderCreateDto {
    String code;
    List<OrderItemDto> items;
    Double cost;
}