package xyz.demorgan.productservice.store.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import xyz.demorgan.productservice.store.entity.Product;

import java.util.List;
import java.util.UUID;

public interface ProductRepository extends JpaRepository<Product, UUID>, JpaSpecificationExecutor<Product> {
    @Query("SELECT DISTINCT p.category FROM Product p WHERE p.visible = true")
    List<String> findAllDistinctCategories();

    @Modifying
    @Query(value = "UPDATE product SET visible = true WHERE id = :id", nativeQuery = true)
    int restoreVisibleById(@Param("id") UUID id);

    @Modifying
    @Query("UPDATE Product p SET p.totalQuantity = :quantity WHERE p.id = :productId")
    void updateTotalQuantity(@Param("productId") UUID productId, @Param("quantity") Long quantity);

    @Query(value = "SELECT * FROM product", nativeQuery = true)
    List<Product> findAllRaw();
}