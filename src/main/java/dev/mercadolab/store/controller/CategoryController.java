package dev.mercadolab.store.controller;

import dev.mercadolab.store.dto.request.CategoryRequest;
import dev.mercadolab.store.dto.request.SubcategoryRequest;
import dev.mercadolab.store.dto.response.CategoriesCountsResponse;
import dev.mercadolab.store.dto.response.CategoriesResponse;
import dev.mercadolab.store.service.CategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {
    private final CategoryService categoryService;

    @GetMapping()
    public ResponseEntity<?> categoriesAndSubcategories() {
        CategoriesResponse response = categoryService.getCategoriesAndSubcategories();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/products")
    public ResponseEntity<?> categoriesProductsCount() {
        CategoriesCountsResponse response = categoryService.getCategoriesCounts();

        return ResponseEntity.ok(response);
    }

    @PostMapping()
    public ResponseEntity<?> createCategories(@Valid @RequestBody CategoryRequest request) {
        categoryService.addCategory(request);
        URI location = URI.create("/api/categories");

        return ResponseEntity.created(location).build();
    }

    @PostMapping("/subcategories")
    public ResponseEntity<?> createSubcategories(@Valid @RequestBody SubcategoryRequest request) {
        categoryService.addSubcategory(request);
        URI location = URI.create("/api/categories");

        return ResponseEntity.created(location).build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteCategory(@PathVariable Long id) {
        categoryService.deleteCategory(id);

        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/subcategories/{id}")
    public ResponseEntity<?> deleteSubcategory(@PathVariable Long id) {
        categoryService.deleteSubcategory(id);

        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateCategory(@PathVariable Long id, @Valid @RequestBody CategoryRequest request) {
        categoryService.updateCategory(id, request);

        return ResponseEntity.noContent().build();
    }

    @PutMapping("/subcategories/{id}")
    public ResponseEntity<?> updateSubcategory(@PathVariable Long id, @Valid @RequestBody SubcategoryRequest request) {
        categoryService.updateSubcategory(id, request);

        return ResponseEntity.noContent().build();
    }
}

