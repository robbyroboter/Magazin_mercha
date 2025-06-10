package xyz.demorgan.productservice.store.filter;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;
import xyz.demorgan.productservice.store.entity.Warehouse;

import java.util.UUID;

public record WarehouseFilter(UUID id, String addressStarts, Long maxCapacity) {
    public Specification<Warehouse> toSpecification() {
        return Specification.where(idSpec())
                .and(addressStartsSpec())
                .and(maxCapacitySpec());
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

    private Specification<Warehouse> maxCapacitySpec() {
        return ((root, query, cb) -> maxCapacity != null
                ? cb.equal(root.get("maxCapacity"), maxCapacity)
                : null);
    }
}