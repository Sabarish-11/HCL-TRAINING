package com.hcltraining.productapi.dto;

import java.util.List;
import org.springframework.data.domain.Page;

public record ProductPageResponse(
        List<ProductResponse> content,
        int page,
        int size,
        long totalElements,
        int totalPages
) {
    public static ProductPageResponse from(Page<ProductResponse> products) {
        return new ProductPageResponse(products.getContent(), products.getNumber(),
                products.getSize(), products.getTotalElements(), products.getTotalPages());
    }
}
