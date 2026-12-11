package dev.mercadolab.store.controller;

import dev.mercadolab.store.dto.ProductFilter;
import dev.mercadolab.store.dto.request.GenericProductRequest;
import dev.mercadolab.store.dto.response.PageResponse;
import dev.mercadolab.store.exception.BadRequestException;
import dev.mercadolab.store.service.GenericProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/products/generics")
@RequiredArgsConstructor
public class GenericProductController {

    private final GenericProductService genericProductService;

    @PostMapping
    public ResponseEntity<?> addGenericProduct(@Valid @RequestBody GenericProductRequest request) {
        genericProductService.addGenericProduct(request);
        URI location = URI.create("/api/products/generics");

        return ResponseEntity.created(location).build();
    }

    @GetMapping("/catalog")
    public ResponseEntity<?> listCatalog(@ModelAttribute ProductFilter filter) {
        List<?> response = genericProductService.getGenericProducts(filter);

        return ResponseEntity.ok(response);
    }

    @GetMapping()
    public ResponseEntity<?> listGenericProducts(@ModelAttribute ProductFilter filter,
                                                 @PageableDefault(size = 20, sort = "id",
                                                         direction = Sort.Direction.DESC) Pageable pageable) {
        Page<?> response = genericProductService.getGenericProducts(filter, pageable);

        if (filter == null || filter.isEmpty()) {
            return ResponseEntity.ok(response.getContent());
        } else {
            return ResponseEntity.ok(new PageResponse<>(response));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateGenericProduct(@PathVariable Long id,
                                                  @Valid @RequestBody GenericProductRequest request) {
        genericProductService.updateGenericProduct(id, request);

        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}")
    public ResponseEntity<?> switchGenericProduct(@PathVariable Long id, @RequestBody Map<String, Boolean> request) {
        Boolean isVisible = request.get("isVisible");
        Boolean isFeatured = request.get("isFeatured");
        if (isVisible != null || isFeatured != null) {
            genericProductService.switchGenericProduct(id, isVisible, isFeatured);
        } else {
            throw new BadRequestException("Invalid body");
        }

        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteGenericProduct(@PathVariable Long id) {
        genericProductService.deleteGenericProduct(id);

        return ResponseEntity.noContent().build();
    }
}

