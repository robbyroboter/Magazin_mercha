package xyz.demorgan.productservice.store.filter;

import org.springframework.data.jpa.domain.Specification;
import xyz.demorgan.productservice.store.entity.Product;
import xyz.demorgan.productservice.store.entity.StockItem;
import xyz.demorgan.productservice.store.entity.Warehouse;

import java.util.UUID;

public record StockItemFilter(UUID productId, UUID warehouseId, Product product, Warehouse warehouse, Long quantityGte, Long quantityLte) {
    public Specification<StockItem> toSpecification() {
        return Specification.allOf(productIdSpec())
                .and(warehouseIdSpec())
                .and(productSpec())
                .and(warehouseSpec())
                .and(quantityGteSpec())
                .and(quantityLteSpec());
    }

    private Specification<StockItem> productIdSpec() {
        return (root, query, cb) -> productId != null
                ? cb.equal(root.get("id").get("productId"), productId)
                : null;
    }

    private Specification<StockItem> warehouseIdSpec() {
        return (root, query, cb) -> warehouseId != null
                ? cb.equal(root.get("id").get("warehouseId"), warehouseId)
                : null;
    }

    private Specification<StockItem> productSpec() {
        return ((root, query, cb) -> product != null
                ? cb.equal(root.get("product"), product)
                : null);
    }

    private Specification<StockItem> warehouseSpec() {
        return ((root, query, cb) -> warehouse != null
                ? cb.equal(root.get("warehouse"), warehouse)
                : null);
    }

    private Specification<StockItem> quantityGteSpec() {
        return ((root, query, cb) -> quantityGte != null
                ? cb.greaterThanOrEqualTo(root.get("quantity"), quantityGte)
                : null);
    }

    private Specification<StockItem> quantityLteSpec() {
        return ((root, query, cb) -> quantityLte != null
                ? cb.lessThanOrEqualTo(root.get("quantity"), quantityLte)
                : null);
    }
}