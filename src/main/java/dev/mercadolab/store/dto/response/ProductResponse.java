package dev.mercadolab.store.dto.response;

import dev.mercadolab.store.domain.model.Product;
import java.math.BigDecimal;

public record ProductResponse(
        Long id,
        String name,
        BigDecimal price,
        Integer quantity,
        String unit,
        BigDecimal subtotal,
        Boolean isEnabled,
        Long genericProductId,
        Long subcategoryId
) {
    public static ProductResponse fromEntity(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getPrice(),
                product.getQuantity(),
                product.getUnit(),
                product.getSubtotal(),
                product.getIsEnabled(),
                product.getGenericProductId(),
                product.getSubcategoryId()
        );
    }
}

