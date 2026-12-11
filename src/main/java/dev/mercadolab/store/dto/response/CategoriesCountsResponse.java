package dev.mercadolab.store.dto.response;

import dev.mercadolab.store.dto.CategoryProductCountDTO;

import java.util.List;

public record CategoriesCountsResponse(
        List<CategoryProductCountDTO> categoryCounts,
        List<CategoryProductCountDTO> subcategoryCounts
){}

