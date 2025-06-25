package xyz.demorgan.productservice.store.filter;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;
import xyz.demorgan.productservice.store.entity.Order;
import xyz.demorgan.productservice.store.entity.Product;

import java.util.UUID;

public record OrderFilter(UUID id, String code, Product product, Double costGte, Double costLte) {
    public Specification<Order> toSpecification() {
        return Specification.where(idSpec())
                .and(codeSpec())
                .and(productSpec())
                .and(costGteSpec())
                .and(costLteSpec());
    }

    private Specification<Order> idSpec() {
        return ((root, query, cb) -> id != null
                ? cb.equal(root.get("id"), id)
                : null);
    }

    private Specification<Order> codeSpec() {
        return ((root, query, cb) -> StringUtils.hasText(code)
                ? cb.equal(root.get("code"), code)
                : null);
    }

    private Specification<Order> productSpec() {
        return ((root, query, cb) -> product != null
                ? cb.equal(root.get("product"), product)
                : null);
    }

    private Specification<Order> costGteSpec() {
        return ((root, query, cb) -> costGte != null
                ? cb.greaterThanOrEqualTo(root.get("cost"), costGte)
                : null);
    }

    private Specification<Order> costLteSpec() {
        return ((root, query, cb) -> costLte != null
                ? cb.lessThanOrEqualTo(root.get("cost"), costLte)
                : null);
    }
}