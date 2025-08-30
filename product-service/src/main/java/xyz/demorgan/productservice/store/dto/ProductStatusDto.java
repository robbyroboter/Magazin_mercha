package xyz.demorgan.productservice.store.dto;

import lombok.Value;

@Value
public class ProductStatusDto {
    ProductDto product;
    boolean visible;
}
