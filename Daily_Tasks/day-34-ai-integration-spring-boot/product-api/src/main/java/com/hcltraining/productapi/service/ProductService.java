package com.hcltraining.productapi.service;

import com.hcltraining.productapi.dto.ProductRequest;
import com.hcltraining.productapi.dto.ProductResponse;
import com.hcltraining.productapi.entity.Product;
import com.hcltraining.productapi.exception.ProductNotFoundException;
import com.hcltraining.productapi.mapper.ProductMapper;
import com.hcltraining.productapi.repository.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductService {
    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Transactional
    public ProductResponse create(ProductRequest request) {
        Product product = productRepository.save(ProductMapper.toEntity(request));
        return ProductMapper.toResponse(product);
    }

    @Transactional(readOnly = true)
    public ProductResponse getById(Long id) {
        return productRepository.findById(id)
                .map(ProductMapper::toResponse)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    @Transactional(readOnly = true)
    public Page<ProductResponse> getProducts(Pageable pageable) {
        return productRepository.findAll(pageable).map(ProductMapper::toResponse);
    }

    @Transactional
    public ProductResponse replace(Long id, ProductRequest request) {
        Product product = findEntity(id);
        product.replace(request.name(), request.description(),
                request.price(), request.quantity());
        return ProductMapper.toResponse(productRepository.save(product));
    }

    @Transactional
    public void delete(Long id) {
        productRepository.delete(findEntity(id));
    }

    private Product findEntity(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }
}
