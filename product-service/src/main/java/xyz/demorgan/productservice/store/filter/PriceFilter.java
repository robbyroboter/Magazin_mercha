package xyz.demorgan.productservice.store.filter;

import org.springframework.data.jpa.domain.Specification;
import xyz.demorgan.productservice.store.entity.Price;
import xyz.demorgan.productservice.store.entity.Product;

import java.time.LocalDateTime;
import java.util.UUID;

public record PriceFilter(UUID id, Double price, LocalDateTime date_fromAfter, LocalDateTime date_toBefore, Product product) {
    public Specification<Price> toSpecification() {
        return Specification.where(idSpec())
                .and(priceSpec())
                .and(date_fromAfterSpec())
                .and(date_toBeforeSpec())
                .and(productSpec());
    }

    private Specification<Price> idSpec() {
        return ((root, query, cb) -> id != null
                ? cb.equal(root.get("id"), id)
                : null);
    }

    private Specification<Price> priceSpec() {
        return ((root, query, cb) -> price != null
                ? cb.equal(root.get("price"), price)
                : null);
    }

    private Specification<Price> date_fromAfterSpec() {
        return ((root, query, cb) -> date_fromAfter != null
                ? cb.greaterThan(root.get("date_from"), date_fromAfter)
                : null);
    }

    private Specification<Price> date_toBeforeSpec() {
        return ((root, query, cb) -> date_toBefore != null
                ? cb.lessThan(root.get("date_to"), date_toBefore)
                : null);
    }

    private Specification<Price> productSpec() {
        return ((root, query, cb) -> product != null
                ? cb.equal(root.get("product"), product)
                : null);
    }
}