package io.github.kevindoestechs.marketplace.product.controller;

import io.github.kevindoestechs.marketplace.product.dto.CreateProductRequest;
import io.github.kevindoestechs.marketplace.product.response.GetProductResponse;
import io.github.kevindoestechs.marketplace.product.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @GetMapping
    public ResponseEntity<Page<GetProductResponse>> getAllProducts(@PageableDefault(size = 20) Pageable pageable){
        return ResponseEntity.ok(productService.findAllProducts(pageable));
    }

    @GetMapping("/{productId}")
    public ResponseEntity<GetProductResponse> getProductById(@PathVariable Long productId){
        return ResponseEntity.ok(productService.findProductById(productId));
    }

    @PostMapping("/create")
    public ResponseEntity<GetProductResponse> createProduct(@RequestParam Long sellerId, @RequestBody CreateProductRequest request){
        return ResponseEntity.ok(productService.createProduct(request, sellerId));
    }

    @PutMapping("/update")
    public ResponseEntity<GetProductResponse> updateProduct(@RequestParam Long productId, @RequestBody CreateProductRequest request){
        return ResponseEntity.ok(productService.updateProduct(productId, request));
    }

    @DeleteMapping("/delete/{productId}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long productId){
        productService.deleteProduct(productId);
        return ResponseEntity.noContent().build();
    }
}
