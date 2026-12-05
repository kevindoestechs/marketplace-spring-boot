package io.github.kevindoestechs.marketplace.product.service;

import io.github.kevindoestechs.marketplace.category.repository.CategoryRepository;
import io.github.kevindoestechs.marketplace.category.response.GetCategoryResponse;
import io.github.kevindoestechs.marketplace.entity.Category;
import io.github.kevindoestechs.marketplace.entity.Product;
import io.github.kevindoestechs.marketplace.entity.User;
import io.github.kevindoestechs.marketplace.entity.link.ProductCategory;
import io.github.kevindoestechs.marketplace.product.dto.CreateProductRequest;
import io.github.kevindoestechs.marketplace.product.repository.ProductCategoryRepository;
import io.github.kevindoestechs.marketplace.product.repository.ProductRepository;
import io.github.kevindoestechs.marketplace.product.repository.projection.ProductCategoryRow;
import io.github.kevindoestechs.marketplace.product.response.GetProductResponse;
import io.github.kevindoestechs.marketplace.shared.exception.BadRequestException;
import io.github.kevindoestechs.marketplace.shared.exception.ResourceNotFoundException;
import io.github.kevindoestechs.marketplace.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final ProductCategoryRepository productCategoryRepository;

    @Transactional(readOnly = true)
    @Override
    public Page<GetProductResponse> findAllProducts(Pageable pageable) {
        //Get products page
        Page<Product> productPage = productRepository.findProductsPage(pageable);

        //Extract all the products ID for pcRow param input
        List<Long> productIds = productPage.stream()
                .map(Product::getProductId).toList();

        //Create hashmap to map id with its respective categories
        Map<Long, List<GetCategoryResponse>> categoriesByProductIdMap = new HashMap<>();

        if(!productIds.isEmpty()){
            List<ProductCategoryRow> pcRows = productCategoryRepository.findCategoryRowsByProductIds(productIds);

            for(ProductCategoryRow row : pcRows){
                GetCategoryResponse ctgResponse = GetCategoryResponse.builder()
                        .categoryId(row.getCategoryId())
                        .name(row.getCategoryName())
                        .build();

                categoriesByProductIdMap
                        .computeIfAbsent(row.getProductId(), ignored -> new ArrayList<>())
                        .add(ctgResponse);
            }
        }

        return productPage.map(product -> GetProductResponse.fromProductAndCategories(
                product,
                categoriesByProductIdMap.getOrDefault(product.getProductId(), List.of())
        ));
    }

    @Override
    public GetProductResponse findProductById(Long productId) {
        Product product = productRepository.findById(productId).orElseThrow(
                () -> new ResourceNotFoundException("Product not found for Id: " + productId)
        );
        List<GetCategoryResponse> responses = getCategoryResponsesByProductId(productId);
        return GetProductResponse.fromProductAndCategories(product, responses);
    }

    @Transactional
    @Override
    public GetProductResponse createProduct(CreateProductRequest request, Long sellerId) {
        User seller = userRepository.findById(sellerId).orElseThrow(
                () -> new ResourceNotFoundException("User not found for Id: " + sellerId)
        );

        //Duplicate categoryId check
        List<Long> categoryIds = request.getCategoryIds();
        checkCategoryDuplicates(categoryIds);

        List<Category> categories = getCategoriesByCategoryIds(request.getCategoryIds());

        Product product = Product.builder()
                .seller(seller)
                .name(request.getName())
                .description(request.getDescription())
                .price(request.getPrice())
                .stockQuantity(request.getStockQuantity())
                .weightGrams(request.getWeightGrams())
                .createdAt(OffsetDateTime.now())
                .build();
        Product savedProduct = productRepository.save(product);

        List<ProductCategory> links = categories.stream()
                .map(category -> {
                    ProductCategory.ProductCategoryId id = new ProductCategory.ProductCategoryId();
                    id.setCategoryId(category.getCategoryId());
                    id.setProductId(savedProduct.getProductId());

                    return ProductCategory.builder()
                            .id(id)
                            .product(savedProduct)
                            .category(category)
                            .build();
                }).toList();
        productCategoryRepository.saveAll(links);

        List<GetCategoryResponse> categoryResponses = categories.stream()
                .map(GetCategoryResponse::fromCategory).toList();
        return GetProductResponse.fromProductAndCategories(savedProduct, categoryResponses);
    }

    @Transactional
    @Override
    public GetProductResponse updateProduct(Long productId, CreateProductRequest request) {
        //Check for existing product
        Product existingProduct = productRepository.findById(productId).orElseThrow(
                () -> new ResourceNotFoundException("Product not found for Id: " + productId)
        );

        //Duplicate categoryId check
        List<Long> categoryIds = request.getCategoryIds();
        checkCategoryDuplicates(categoryIds);

        List<Category> categories = getCategoriesByCategoryIds(request.getCategoryIds());

        existingProduct.setName(request.getName());
        existingProduct.setDescription(request.getDescription());
        existingProduct.setPrice(request.getPrice());
        existingProduct.setStockQuantity(request.getStockQuantity());
        existingProduct.setWeightGrams(request.getWeightGrams());
        existingProduct.setUpdatedAt(OffsetDateTime.now());

        //Link table operations
        List<ProductCategory> existingLinks = productCategoryRepository.findCategoriesByProductId(productId);
        Set<Long> requestedCategoryIds = new HashSet<>(categoryIds);
        Set<Long> existingCategoryIds =  existingLinks.stream()
                .map(link -> link.getId().getCategoryId())
                .collect(Collectors.toSet());

        List<ProductCategory> toRemove = existingLinks.stream()
                .filter(link -> !requestedCategoryIds.contains(link.getId().getCategoryId()))
                .toList();
        productCategoryRepository.deleteAll(toRemove);

        List<ProductCategory> toAdd = categories.stream()
                .filter(category -> !existingCategoryIds.contains(category.getCategoryId()))
                .map(category -> {
                    ProductCategory.ProductCategoryId id = new ProductCategory.ProductCategoryId();
                    id.setProductId(productId);
                    id.setCategoryId(category.getCategoryId());

                    return ProductCategory.builder()
                            .id(id)
                            .product(existingProduct)
                            .category(category)
                            .build();
                }).toList();
        productCategoryRepository.saveAll(toAdd);

        List<GetCategoryResponse> categoryResponses = categories.stream()
                .map(GetCategoryResponse::fromCategory).toList();
        return GetProductResponse.fromProductAndCategories(existingProduct, categoryResponses);
    }

    @Transactional
    @Override
    public void deleteProduct(Long productId) {
        Product existingProduct = productRepository.findById(productId).orElseThrow(
                () -> new ResourceNotFoundException("Product not found for Id: " + productId)
        );
        productRepository.delete(existingProduct);
    }

    // Method extraction for ctg validation
    private List<Category> getCategoriesByCategoryIds(List<Long> categoryIds){
        return categoryIds.stream()
                .map(categoryId -> categoryRepository.findById(categoryId).orElseThrow(
                        () -> new ResourceNotFoundException("Category not found for Id: " + categoryId))
                ).toList();
    }
    private void checkCategoryDuplicates(List<Long> categoryIds){
        if(categoryIds.size() != new HashSet<>(categoryIds).size()){
            throw new BadRequestException("Duplicate category IDs are not allowed");
        }
    }
    private List<GetCategoryResponse> getCategoryResponsesByProductId(Long productId){
        List<ProductCategory> productCategories = productCategoryRepository.findCategoriesByProductId(productId);
        List<Long> categoryIds = productCategories.stream()
                .map(productCategory -> {
                    return productCategory.getId().getCategoryId();
                }).toList();
        List<Category> categories = getCategoriesByCategoryIds(categoryIds);
        List<GetCategoryResponse> responses = categories.stream()
                .map(GetCategoryResponse::fromCategory).toList();
        return responses;
    }
}
