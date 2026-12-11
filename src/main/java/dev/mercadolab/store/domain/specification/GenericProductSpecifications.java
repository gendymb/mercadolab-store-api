package dev.mercadolab.store.domain.specification;

import dev.mercadolab.store.domain.model.GenericProduct;
import dev.mercadolab.store.dto.ProductFilter;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class GenericProductSpecifications {

    public static Specification<GenericProduct> onlyVisibles() {
        return (root, query, cb) -> cb.equal(root.get("isVisible"),true);
    }

    public static Specification<GenericProduct> onlyFeatured() {
        return (root, query, cb) -> cb.equal(root.get("isFeatured"),true);
    }

    public static Specification<GenericProduct> filtered(ProductFilter filters) {
        return (root, query, cb) -> {
            if (filters.categoryId() != null && filters.categoryId() == -1) {
                return cb.conjunction();
            }

            List<Predicate> predicates = new ArrayList<>();

            if (filters.categoryId() != null) {
                predicates.add(cb.equal(root.join("subcategory").get("categoryId"), filters.categoryId()));
            }

            if (filters.name() != null && !filters.name().isBlank()) {
                String likePattern = "%" + filters.name().toLowerCase() + "%";
                predicates.add(cb.like(cb.lower(root.get("name")), likePattern));
            }

            if (filters.subcategoryId() != null) {
                predicates.add(cb.equal(root.join("subcategory").get("id"), filters.subcategoryId()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}

