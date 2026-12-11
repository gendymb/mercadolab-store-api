package dev.mercadolab.store.controller;

import dev.mercadolab.store.dto.ProductFilter;
import dev.mercadolab.store.dto.request.ProductRequest;
import dev.mercadolab.store.dto.response.PageResponse;
import dev.mercadolab.store.exception.BadRequestException;
import dev.mercadolab.store.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.Map;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @PostMapping
    public ResponseEntity<?> create(@Valid @RequestBody ProductRequest product) {
        productService.addProduct(product);
        URI location = URI.create("/api/products");

        return ResponseEntity.created(location).build();
    }

    @GetMapping
    public ResponseEntity<?> list(@ModelAttribute ProductFilter filter,
                                  @PageableDefault(size = 20, sort = "id",
                                          direction = Sort.Direction.DESC) Pageable pageable) {
        Page<?> response = productService.getProducts(filter, pageable);

        return ResponseEntity.ok(new PageResponse<>(response));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @Valid @RequestBody ProductRequest product) {
        productService.updateProduct(id, product);

        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}")
    public ResponseEntity<?> switchProduct(@PathVariable Long id, @RequestBody Map<String, Boolean> request) {
        Boolean isEnabled = request.get("isEnabled");
        if (isEnabled != null) {
            productService.switchProduct(id, isEnabled);
        } else {
            throw new BadRequestException("Invalid body");
        }

        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteGenericProduct(@PathVariable Long id) {
        productService.deleteProduct(id);

        return ResponseEntity.noContent().build();
    }
}
