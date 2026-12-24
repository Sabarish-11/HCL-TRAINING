package com.hcltraining.productapi.controller;

import com.hcltraining.productapi.dto.ProductPageResponse;
import com.hcltraining.productapi.dto.ProductRequest;
import com.hcltraining.productapi.dto.ProductResponse;
import com.hcltraining.productapi.exception.InvalidRequestException;
import com.hcltraining.productapi.service.ProductService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.Set;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/products")
public class ProductController {
    private static final int MAX_PAGE_SIZE = 100;
    private static final Set<String> SORT_FIELDS =
            Set.of("id", "name", "description", "price", "quantity");

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @PostMapping
    public ResponseEntity<ProductResponse> createProduct(
            @Valid @RequestBody ProductRequest request) {
        ProductResponse created = productService.create(request);
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getProduct(@PathVariable Long id) {
        requirePositiveId(id);
        return ResponseEntity.ok(productService.getById(id));
    }

    @GetMapping
    public ResponseEntity<ProductPageResponse> getProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.ASC)
            Pageable pageable) {
        if (page < 0) {
            throw new InvalidRequestException("Page number cannot be negative.");
        }
        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw new InvalidRequestException("Page size must be between 1 and 100.");
        }
        boolean hasUnsupportedSort = pageable.getSort().stream()
                .anyMatch(order -> !SORT_FIELDS.contains(order.getProperty()));
        if (hasUnsupportedSort) {
            throw new InvalidRequestException(
                    "Unsupported sort field. Allowed fields: id, name, description, price, quantity.");
        }

        Pageable validatedPageable = PageRequest.of(page, size, pageable.getSort());
        Page<ProductResponse> products = productService.getProducts(validatedPageable);
        return ResponseEntity.ok(ProductPageResponse.from(products));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductResponse> replaceProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductRequest request) {
        requirePositiveId(id);
        return ResponseEntity.ok(productService.replace(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        requirePositiveId(id);
        productService.delete(id);
        return ResponseEntity.noContent().build();
    }

    private void requirePositiveId(Long id) {
        if (id == null || id <= 0) {
            throw new InvalidRequestException("Product id must be positive.");
        }
    }
}
