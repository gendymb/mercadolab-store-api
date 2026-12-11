package dev.mercadolab.store.dto.response;

import dev.mercadolab.store.dto.CategoryDTO;
import dev.mercadolab.store.dto.SubcategoryDTO;

import java.util.List;

public record CategoriesResponse(
   List<CategoryDTO> categories,
   List<SubcategoryDTO> subcategories
) {}

