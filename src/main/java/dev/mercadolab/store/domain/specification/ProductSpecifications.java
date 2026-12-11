package dev.mercadolab.store.domain.specification;

import dev.mercadolab.store.domain.model.Product;
import dev.mercadolab.store.dto.ProductFilter;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class ProductSpecifications {

    public static Specification<Product> filtered(ProductFilter filters) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (filters.name() != null && !filters.name().isBlank()) {
                String likePattern = "%" + filters.name().toLowerCase() + "%";
                predicates.add(cb.like(cb.lower(root.get("name")), likePattern));
            }

            if (filters.subcategoryId() != null) {
                predicates.add(cb.equal(root.join("subcategory").get("id"), filters.subcategoryId()));
            }

            if (filters.categoryId() != null) {
                predicates.add(cb.equal(root.join("subcategory").get("categoryId"), filters.categoryId()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}

