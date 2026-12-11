package dev.mercadolab.store.dto.response;

import dev.mercadolab.store.domain.model.GenericProduct;
import java.math.BigDecimal;

public record GenericProductResponse(
        Long id,
        String name,
        String description,
        BigDecimal minPrice,
        BigDecimal maxPrice,
        String image,
        Long subcategoryId,
        Boolean isFeatured,
        Boolean isVisible
) {
    public static GenericProductResponse fromEntity(GenericProduct genericProduct) {
        return new GenericProductResponse(
                genericProduct.getId(),
                genericProduct.getName(),
                genericProduct.getDescription(),
                genericProduct.getMinPrice(),
                genericProduct.getMaxPrice(),
                genericProduct.getImage(),
                genericProduct.getSubcategoryId(),
                genericProduct.getIsFeatured(),
                genericProduct.getIsVisible()
        );
    }
}


