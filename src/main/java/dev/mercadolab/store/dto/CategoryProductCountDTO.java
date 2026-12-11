package dev.mercadolab.store.dto;

public record CategoryProductCountDTO(
   Long id,
   Long productsCount,
   Long genericProductsCount
) {}

