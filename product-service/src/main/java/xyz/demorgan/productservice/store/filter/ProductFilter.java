package xyz.demorgan.productservice.store.filter;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;
import xyz.demorgan.productservice.store.entity.Product;

import java.util.List;
import java.util.UUID;

public record ProductFilter(UUID id, String categoryStarts, List<String> categories, Long code, String nameStarts, String nameContains, Double priceGte, Double priceLte, String photo,
                            String description, Boolean inStock) {
    public Specification<Product> toSpecification() {
        return Specification.where(idSpec())
                .and(categoryStartsSpec())
                .and(categoriesSpec())
                .and(codeSpec())
                .and(nameStartsSpec())
                .and(nameContainsSpec())
                .and(priceGteSpec())
                .and(priceLteSpec())
                .and(photoSpec())
                .and(descriptionSpec())
                .and(inStockSpec());
    }

    private Specification<Product> idSpec() {
        return ((root, query, cb) -> id != null
                ? cb.equal(root.get("id"), id)
                : null);
    }

    private Specification<Product> categoryStartsSpec() {
        return ((root, query, cb) -> StringUtils.hasText(categoryStarts)
                ? cb.like(cb.lower(root.get("category")), categoryStarts.toLowerCase() + "%")
                : null);
    }

    private Specification<Product> categoriesSpec() {
        return (root, query, cb) -> categories != null && !categories.isEmpty()
                ? root.get("category").in(categories)
                : null;
    }

    private Specification<Product> codeSpec() {
        return ((root, query, cb) -> code != null
                ? cb.equal(root.get("code"), code)
                : null);
    }

    private Specification<Product> nameStartsSpec() {
        return ((root, query, cb) -> StringUtils.hasText(nameStarts)
                ? cb.like(cb.lower(root.get("name")), nameStarts.toLowerCase() + "%")
                : null);
    }

    private Specification<Product> nameContainsSpec() {
        return ((root, query, cb) -> StringUtils.hasText(nameContains)
                ? cb.like(cb.lower(root.get("name")), "%" + nameContains.toLowerCase() + "%")
                : null);
    }

    private Specification<Product> priceGteSpec() {
        return ((root, query, cb) -> priceGte != null
                ? cb.greaterThanOrEqualTo(root.get("price"), priceGte)
                : null);
    }

    private Specification<Product> priceLteSpec() {
        return ((root, query, cb) -> priceLte != null
                ? cb.lessThanOrEqualTo(root.get("price"), priceLte)
                : null);
    }

    private Specification<Product> photoSpec() {
        return ((root, query, cb) -> StringUtils.hasText(photo)
                ? cb.equal(root.get("photo"), photo)
                : null);
    }

    private Specification<Product> descriptionSpec() {
        return ((root, query, cb) -> StringUtils.hasText(description)
                ? cb.equal(root.get("description"), description)
                : null);
    }

    private Specification<Product> inStockSpec() {
        return (root, query, cb) -> inStock != null && inStock
                ? cb.greaterThan(root.get("totalQuantity"), 0)
                : null;
    }
}