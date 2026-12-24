package com.hcltraining.productapi.mapper;

import com.hcltraining.productapi.dto.ProductRequest;
import com.hcltraining.productapi.dto.ProductResponse;
import com.hcltraining.productapi.entity.Product;

public final class ProductMapper {
    private ProductMapper() {
    }

    public static Product toEntity(ProductRequest request) {
        return new Product(request.name(), request.description(),
                request.price(), request.quantity());
    }

    public static ProductResponse toResponse(Product product) {
        return new ProductResponse(product.getId(), product.getName(),
                product.getDescription(), product.getPrice(), product.getQuantity());
    }
}
