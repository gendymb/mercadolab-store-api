package dev.mercadolab.store.dto;

public record ProductFilter(
        Long categoryId,
        Long subcategoryId,
        String name
) {
    public boolean isEmpty() {
        return this.categoryId == null
                && this.subcategoryId == null
                && this.name == null;
    }
}

