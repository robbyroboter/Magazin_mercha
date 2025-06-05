package xyz.demorgan.productservice.store.filter;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;
import xyz.demorgan.productservice.store.entity.Order;
import xyz.demorgan.productservice.store.entity.Product;

public record OrderFilter(Long id, String code, Product product, Double cost) {
    public Specification<Order> toSpecification() {
        return Specification.where(idSpec())
                .and(codeSpec())
                .and(productSpec())
                .and(costSpec());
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

    private Specification<Order> costSpec() {
        return ((root, query, cb) -> cost != null
                ? cb.equal(root.get("cost"), cost)
                : null);
    }
}