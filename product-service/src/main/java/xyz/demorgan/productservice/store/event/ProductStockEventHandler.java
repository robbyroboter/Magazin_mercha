package xyz.demorgan.productservice.store.event;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import xyz.demorgan.productservice.store.repo.ProductRepository;
import xyz.demorgan.productservice.store.repo.StockItemRepository;

@Service
@RequiredArgsConstructor
public class ProductStockEventHandler {
    private final StockItemRepository stockItemRepository;
    private final ProductRepository productRepository;

    @TransactionalEventListener(phase = TransactionPhase.BEFORE_COMMIT)
    public void handleProductStockChanged(ProductStockChangedEvent event) {
        Long totalQuantity = stockItemRepository.sumCountByProductId(event.getProductId());
        productRepository.updateTotalQuantity(event.getProductId(), totalQuantity != null ? totalQuantity : 0L);
    }
}
