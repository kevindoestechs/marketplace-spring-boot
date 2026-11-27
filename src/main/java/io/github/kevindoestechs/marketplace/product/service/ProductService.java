package io.github.kevindoestechs.marketplace.product.service;

import io.github.kevindoestechs.marketplace.product.dto.CreateProductRequest;
import io.github.kevindoestechs.marketplace.product.response.GetProductResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ProductService {
    List<GetProductResponse> findAllProducts();
    Page<GetProductResponse> findAllProducts(Pageable pageable);
    GetProductResponse findProductById(Long id);
    GetProductResponse createProduct(CreateProductRequest request, Long sellerId);
    GetProductResponse updateProduct(Long productId, CreateProductRequest request);
    void deleteProduct(Long productId);
}
