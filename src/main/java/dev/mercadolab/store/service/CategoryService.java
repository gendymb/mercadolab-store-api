package dev.mercadolab.store.service;

import dev.mercadolab.store.domain.model.Category;
import dev.mercadolab.store.domain.model.Subcategory;
import dev.mercadolab.store.domain.repository.CategoryRepository;
import dev.mercadolab.store.domain.repository.GenericProductRepository;
import dev.mercadolab.store.domain.repository.ProductRepository;
import dev.mercadolab.store.domain.repository.SubcategoryRepository;
import dev.mercadolab.store.dto.CategoryProductCountDTO;
import dev.mercadolab.store.dto.request.CategoryRequest;
import dev.mercadolab.store.dto.request.SubcategoryRequest;
import dev.mercadolab.store.dto.response.CategoriesCountsResponse;
import dev.mercadolab.store.dto.response.CategoriesResponse;
import dev.mercadolab.store.dto.CategoryDTO;
import dev.mercadolab.store.dto.SubcategoryDTO;
import dev.mercadolab.store.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final SubcategoryRepository subcategoryRepository;
    private final ProductRepository productRepository;
    private final GenericProductRepository genericProductRepository;

    @Transactional(readOnly = true)
    @Cacheable(value = "categoriesCache", key = "'all'")
    public CategoriesResponse getCategoriesAndSubcategories() {
        List<CategoryDTO> categories = categoryRepository.findAll().stream()
                .map(CategoryDTO::fromEntity)
                .toList();

        List<SubcategoryDTO> subcategories = subcategoryRepository.findAll().stream()
                .map(SubcategoryDTO::fromEntity)
                .toList();

        return new CategoriesResponse(categories, subcategories);
    }

    @CacheEvict(value = "categoriesCache", key = "'all'")
    public void addCategory(CategoryRequest request) {

        Category category = Category.builder()
                .name(request.category())
                .timestamp(OffsetDateTime.now())
                .build();

        categoryRepository.save(category);
    }

    @Transactional
    @CacheEvict(value = "categoriesCache", key = "'all'")
    public void addSubcategory(SubcategoryRequest request) {

        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new NotFoundException("Category not found with id: " + request.categoryId()));

        Subcategory subcategory = Subcategory.builder()
                .category(category)
                .name(request.subcategory())
                .timestamp(OffsetDateTime.now())
                .build();

        subcategoryRepository.save(subcategory);
    }

    @Transactional
    @CacheEvict(value = "categoriesCache", key = "'all'")
    public void deleteCategory(Long categoryId) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new NotFoundException("Category not found with id: " + categoryId));

        List<Subcategory> subcategories = subcategoryRepository.findByCategory(category);

        productRepository.unsetSubcategories(subcategories);
        genericProductRepository.unsetSubcategories(subcategories);

        categoryRepository.delete(category);
    }

    @Transactional
    @CacheEvict(value = "categoriesCache", key = "'all'")
    public void deleteSubcategory(Long subcategoryId) {
        Subcategory subcategory = subcategoryRepository.findById(subcategoryId)
                .orElseThrow(() -> new NotFoundException("Subcategory not found with id: " + subcategoryId));

        productRepository.unsetSubcategory(subcategory);
        genericProductRepository.unsetSubcategory(subcategory);

        subcategoryRepository.delete(subcategory);
    }

    @Transactional
    @CacheEvict(value = "categoriesCache", key = "'all'")
    public void updateCategory(Long id, CategoryRequest request) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Category not found with id: " + id));

        category.setName(request.category());

        categoryRepository.save(category);
    }

    @Transactional
    @CacheEvict(value = "categoriesCache", key = "'all'")
    public void updateSubcategory(Long id, SubcategoryRequest request) {
        Subcategory subcategory = subcategoryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Subcategory not found with id: " + id));

        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new NotFoundException("Category not found with id: " + request.categoryId()));

        subcategory.setName(request.subcategory());
        subcategory.setCategory(category);

        subcategoryRepository.save(subcategory);
    }

    @Transactional(readOnly = true)
    public CategoriesCountsResponse getCategoriesCounts() {
        List<CategoryProductCountDTO> categoryCounts = categoryRepository.countProductsByCategory();
        List<CategoryProductCountDTO> subcategoryCounts = subcategoryRepository.countProductsBySubcategory();

        return new CategoriesCountsResponse(categoryCounts, subcategoryCounts);
    }
}

