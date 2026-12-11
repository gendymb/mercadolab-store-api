package dev.mercadolab.store.service;

import dev.mercadolab.store.domain.model.GenericProduct;
import dev.mercadolab.store.domain.model.Product;
import dev.mercadolab.store.domain.model.Subcategory;
import dev.mercadolab.store.domain.repository.GenericProductRepository;
import dev.mercadolab.store.domain.repository.ProductRepository;
import dev.mercadolab.store.domain.repository.SubcategoryRepository;
import dev.mercadolab.store.domain.specification.ProductSpecifications;
import dev.mercadolab.store.dto.*;
import dev.mercadolab.store.dto.request.ProductRequest;
import dev.mercadolab.store.dto.response.ProductResponse;
import dev.mercadolab.store.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final GenericProductService genericProductService;
    private final ProductRepository productRepository;
    private final GenericProductRepository genericProductRepository;
    private final SubcategoryRepository subcategoryRepository;

    @Transactional
    public void addProduct(ProductRequest dto) {
        Subcategory subcategory = dto.subcategoryId() != null
                ? subcategoryRepository.findById(dto.subcategoryId())
                .orElseThrow(() -> new NotFoundException("Subcategory not found with id: " + dto.subcategoryId()))
                : null;

        GenericProduct genericProduct = dto.genericProductId() != null
                ? genericProductRepository.findById(dto.genericProductId())
                .orElseThrow(() -> new NotFoundException("Generic Product not found with id: " + dto.genericProductId()))
                : null;

        boolean isEnabled = dto.isEnabled() && dto.quantity() != 0;

        if (genericProduct != null && isEnabled) {
            genericProductService.checkNewRangeGenericProduct(genericProduct, dto.price(),true);
        }

        Product product = Product.builder()
                .name(dto.name())
                .price(dto.price())
                .quantity(dto.quantity())
                .unit(dto.unit())
                .subtotal(dto.price().multiply(BigDecimal.valueOf(dto.quantity())))
                .subcategory(subcategory)
                .genericProduct(genericProduct)
                .isEnabled(isEnabled)
                .timestamp(OffsetDateTime.now())
                .build();

        productRepository.save(product);
    }

    @Transactional(readOnly = true)
    public Page<ProductResponse> getProducts(ProductFilter filters, Pageable pageable) {
        Specification<Product> spec = (root, query, cb) -> cb.conjunction();

        if (filters != null && !filters.isEmpty()) {
            spec = spec.and(ProductSpecifications.filtered(filters));
        }

        return productRepository.findAll(spec, pageable)
                .map(ProductResponse::fromEntity);
    }

    @Transactional
    public void updateProduct(Long id, ProductRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Product no found with id: " + id));

        Subcategory subcategory = request.subcategoryId() != null
                ? subcategoryRepository.findById(request.subcategoryId())
                .orElseThrow(() -> new NotFoundException("Subcategory not found with id: " + request.subcategoryId()))
                : null;

        GenericProduct genericProduct = request.genericProductId() != null
                ? genericProductRepository.findById(request.genericProductId())
                .orElseThrow(() -> new NotFoundException("GenericProduct not found with id: " + request.genericProductId()))
                : null;

        boolean isEnabled = request.isEnabled() && request.quantity() != 0;

        if (!product.getIsEnabled() && isEnabled && genericProduct != null){
            genericProductService.checkNewRangeGenericProduct(genericProduct,request.price(),true);
        } else if (product.getIsEnabled() && !isEnabled && product.getGenericProduct() != null) {
            genericProductService.checkNewRangeGenericProduct(product.getGenericProduct(), product.getPrice(),false);
        } else if (product.getIsEnabled() && isEnabled) {
            if (!Objects.equals(product.getGenericProduct(), genericProduct)) {
                if (product.getGenericProduct() == null) { //if didn't have generic
                    genericProductService.checkNewRangeGenericProduct(genericProduct, request.price(),true);
                } else if (genericProduct == null) {    //if removed generic
                    genericProductService.checkNewRangeGenericProduct(product.getGenericProduct(), product.getPrice(),false);
                } else {    //if change one for another
                    genericProductService.checkNewRangeGenericProduct(product.getGenericProduct(), product.getPrice(),false);
                    genericProductService.checkNewRangeGenericProduct(genericProduct, request.price(),true);
                }
            } else if (!product.getPrice().equals(request.price()) && product.getGenericProduct() != null) {
                genericProductService.checkNewRangeGenericProduct(product.getGenericProduct(), product.getPrice(),false);
                genericProductService.checkNewRangeGenericProduct(product.getGenericProduct(), request.price(),true);
            }
        }

        product.setName(request.name());
        product.setPrice(request.price());
        product.setQuantity(request.quantity());
        product.setUnit(request.unit());
        product.setSubtotal(request.price().multiply(BigDecimal.valueOf(request.quantity())));
        product.setSubcategory(subcategory);
        product.setGenericProduct(genericProduct);
        product.setIsEnabled(isEnabled);

        productRepository.save(product);
    }

    @Transactional
    public void switchProduct(Long id, Boolean isEnabled) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Product no found with id: " + id));

        if (product.getGenericProduct() != null) {
            genericProductService.checkNewRangeGenericProduct(product.getGenericProduct(), product.getPrice(), isEnabled);
        }

        product.setIsEnabled(isEnabled);
        productRepository.save(product);
    }

    @Transactional
    public void deleteProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Product no found with id: " + id));

        if (product.getGenericProduct() != null) {
            genericProductService.checkNewRangeGenericProduct(product.getGenericProduct(), product.getPrice(), false);
        }
        productRepository.delete(product);
    }

}

