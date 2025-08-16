package xyz.demorgan.productservice.store.event;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.UUID;

@Getter
@AllArgsConstructor
public class ProductStockChangedEvent {

    private final UUID productId;

}
