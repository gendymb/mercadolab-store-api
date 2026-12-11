package dev.mercadolab.store.service;

import dev.mercadolab.store.domain.model.GenericProduct;
import dev.mercadolab.store.domain.model.Subcategory;
import dev.mercadolab.store.domain.repository.GenericProductRepository;
import dev.mercadolab.store.domain.repository.ProductRepository;
import dev.mercadolab.store.domain.repository.SubcategoryRepository;
import dev.mercadolab.store.domain.specification.GenericProductSpecifications;
import dev.mercadolab.store.dto.ProductFilter;
import dev.mercadolab.store.dto.request.GenericProductRequest;
import dev.mercadolab.store.dto.response.GenericProductResponse;
import dev.mercadolab.store.dto.response.GenericProductShortResponse;
import dev.mercadolab.store.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class GenericProductService {

    private final GenericProductRepository genericProductRepository;
    private final ProductRepository productRepository;
    private final SubcategoryRepository subcategoryRepository;
    private final ImageService imageService;

    @Transactional
    @CacheEvict(value = "catalogCache", allEntries = true)
    public void addGenericProduct(GenericProductRequest request) {
        Subcategory subcategory = request.subcategoryId() != null
                ? subcategoryRepository.findById(request.subcategoryId())
                .orElseThrow(() -> new NotFoundException("Subcategory not found with id: " + request.subcategoryId()))
                : null;

        GenericProduct genericProduct = GenericProduct.builder()
                .name(request.name())
                .description(request.description())
                .image(request.image())
                .minPrice(BigDecimal.ZERO)
                .maxPrice(BigDecimal.ZERO)
                .isVisible(request.isVisible())
                .subcategory(subcategory)
                .isFeatured(request.isFeatured())
                .timestamp(OffsetDateTime.now())
                .build();

        genericProductRepository.save(genericProduct);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "catalogCache", key = "T(String).valueOf("
            + "(#filters == null || #filters.isEmpty()) ? 'featured' : "
            + "(#filters.categoryId != null && #filters.categoryId == -1 ? 'allVisible' : ''))"
            , condition = "#filters == null || #filters.isEmpty() || #filters.categoryId() == -1")
    public List<GenericProductResponse> getGenericProducts(ProductFilter filters) {
        Specification<GenericProduct> spec = (root,
                                              query, cb) -> cb.conjunction();

        spec = spec.and(GenericProductSpecifications.onlyVisibles());

        if (filters == null || filters.isEmpty()) {
            spec = spec.and(GenericProductSpecifications.onlyFeatured());
        } else {
            spec = spec.and(GenericProductSpecifications.filtered(filters));
        }

        return genericProductRepository.findAll(spec).stream()
                .map(GenericProductResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public Page<?> getGenericProducts(ProductFilter filters, Pageable pageable) {
        Specification<GenericProduct> spec = (root,
                                              query, cb) -> cb.conjunction();

        if (filters == null || filters.isEmpty()) {
            return new PageImpl<>(genericProductRepository.findAll().stream()
                    .map(GenericProductShortResponse::fromEntity).toList());
        } else {
            spec = spec.and(GenericProductSpecifications.filtered(filters));
        }

        return genericProductRepository.findAll(spec, pageable)
                .map(GenericProductResponse::fromEntity);
    }

    @Transactional
    @CacheEvict(value = "catalogCache", allEntries = true)
    public void updateGenericProduct(Long id, GenericProductRequest request) {
        GenericProduct genericProduct = genericProductRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Generic Product not found with id: " + id));

        Subcategory subcategory = request.subcategoryId() != null
                ? subcategoryRepository.findById(request.subcategoryId())
                .orElseThrow(() -> new NotFoundException("Subcategory not found with id: " + request.subcategoryId()))
                : null;

        if (!genericProduct.getImage().isBlank() && !request.image().equals(genericProduct.getImage())) {
            imageService.deleteImage(genericProduct.getImage());
        }

        genericProduct.setName(request.name());
        genericProduct.setDescription(request.description());
        genericProduct.setImage(request.image());
        genericProduct.setSubcategory(subcategory);
        genericProduct.setIsVisible(request.isVisible());
        genericProduct.setIsFeatured(request.isFeatured());

        genericProductRepository.save(genericProduct);
    }

    @Transactional
    @CacheEvict(value = "catalogCache", allEntries = true)
    public void switchGenericProduct(Long id, Boolean isVisible, Boolean isFeatured) {
        GenericProduct genericProduct = genericProductRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Generic Product no found with id: " + id));

        if (isVisible != null) {
            genericProduct.setIsVisible(isVisible);
        }
        if (isFeatured != null) {
            genericProduct.setIsFeatured(isFeatured);
        }

        genericProductRepository.save(genericProduct);
    }

    @Transactional
    @CacheEvict(value = "catalogCache", allEntries = true)
    public void deleteGenericProduct(Long id) {
        GenericProduct genericProduct = genericProductRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Generic Product no found with id: " + id));

        productRepository.unsetGenericProduct(genericProduct);

        if (genericProduct.getImage() != null && !genericProduct.getImage().isBlank()) {
            imageService.deleteImage(genericProduct.getImage());
        }

        genericProductRepository.delete(genericProduct);
    }

    public void checkNewRangeGenericProduct(GenericProduct genericProduct, BigDecimal productPrice, boolean productAdded) {
        BigDecimal minPrice = genericProduct.getMinPrice();
        BigDecimal maxPrice = genericProduct.getMaxPrice();


        if (productAdded) {
            if (productPrice.compareTo(maxPrice) >= 0) {
                genericProduct.setMaxPrice(productPrice);
            }
            if (productPrice.compareTo(minPrice) <= 0 || minPrice.compareTo(BigDecimal.ZERO) == 0) {
                genericProduct.setMinPrice(productPrice);
            }
        } else {
            List<BigDecimal> prices = productRepository.findPriceByGenericProductId(genericProduct.getId());
            prices.remove(productPrice);

            if (prices.isEmpty()) {
                genericProduct.setMinPrice(BigDecimal.ZERO);
                genericProduct.setMaxPrice(BigDecimal.ZERO);
            } else {
                if (productPrice.compareTo(maxPrice) >= 0) {
                    BigDecimal newMaxPrice = prices.stream()
                            .max(Comparator.naturalOrder())
                            .orElse(BigDecimal.ZERO);
                    genericProduct.setMaxPrice(newMaxPrice);
                }
                if (productPrice.compareTo(minPrice) <= 0) {
                    BigDecimal newMinPrice = prices.stream()
                            .min(Comparator.naturalOrder())
                            .orElse(BigDecimal.ZERO);
                    genericProduct.setMinPrice(newMinPrice);
                }
            }
        }

        genericProductRepository.save(genericProduct);
    }

}

