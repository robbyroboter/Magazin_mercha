package xyz.demorgan.productservice.store.filter;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;
import xyz.demorgan.productservice.store.entity.Warehouse;

public record WarehouseFilter(Long id, String addressStarts, Long maxCapacityGt) {
    public Specification<Warehouse> toSpecification() {
        return Specification.where(idSpec())
                .and(addressStartsSpec())
                .and(maxCapacityGtSpec());
    }

    private Specification<Warehouse> idSpec() {
        return ((root, query, cb) -> id != null
                ? cb.equal(root.get("id"), id)
                : null);
    }

    private Specification<Warehouse> addressStartsSpec() {
        return ((root, query, cb) -> StringUtils.hasText(addressStarts)
                ? cb.like(cb.lower(root.get("address")), addressStarts.toLowerCase() + "%")
                : null);
    }

    private Specification<Warehouse> maxCapacityGtSpec() {
        return ((root, query, cb) -> maxCapacityGt != null
                ? cb.greaterThan(root.get("maxCapacity"), maxCapacityGt)
                : null);
    }
}