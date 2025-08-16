package xyz.demorgan.productservice.store.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import xyz.demorgan.productservice.store.entity.Order;
import xyz.demorgan.productservice.store.entity.StockItem;
import xyz.demorgan.productservice.store.entity.StockItemId;

import java.util.List;
import java.util.UUID;

public interface StockItemRepository extends JpaRepository<StockItem, StockItemId>, JpaSpecificationExecutor<StockItem> {
    @Query("SELECT COALESCE(SUM(s.quantity), 0) FROM StockItem s WHERE s.product.id = :productId")
    Long sumCountByProductId(@Param("productId") UUID productId);

    @Query("SELECT s FROM StockItem s WHERE s.product.id = :productId")
    List<StockItem> findStockItemsByProductId(@Param("productId") UUID productId);
}