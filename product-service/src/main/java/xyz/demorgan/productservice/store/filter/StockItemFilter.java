package xyz.demorgan.productservice.store.filter;

import org.springframework.data.jpa.domain.Specification;
import xyz.demorgan.productservice.store.entity.Product;
import xyz.demorgan.productservice.store.entity.StockItem;
import xyz.demorgan.productservice.store.entity.Warehouse;

public record StockItemFilter(Long id, Product product, Warehouse warehouse, Long quantityGt) {
    public Specification<StockItem> toSpecification() {
        return Specification.where(idSpec())
                .and(productSpec())
                .and(warehouseSpec())
                .and(quantityGtSpec());
    }

    private Specification<StockItem> idSpec() {
        return ((root, query, cb) -> id != null
                ? cb.equal(root.get("id"), id)
                : null);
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

    private Specification<StockItem> quantityGtSpec() {
        return ((root, query, cb) -> quantityGt != null
                ? cb.greaterThan(root.get("quantity"), quantityGt)
                : null);
    }
}