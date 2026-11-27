package io.github.kevindoestechs.marketplace.product.response;

import io.github.kevindoestechs.marketplace.category.response.GetCategoryResponse;
import io.github.kevindoestechs.marketplace.entity.Product;
import lombok.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class GetProductResponse {
    private Long productId;
    private String name;
    private BigDecimal price;
    private String description;
    private Integer stockQuantity;
    private BigDecimal weightGrams;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
    private List<GetCategoryResponse> categoryResponses;

    public static GetProductResponse fromProductAndCategories
            (Product product, List<GetCategoryResponse> categoryResponses){

        return GetProductResponse.builder()
                .productId(product.getProductId())
                .name(product.getName())
                .price(product.getPrice())
                .description(product.getDescription())
                .stockQuantity(product.getStockQuantity())
                .weightGrams(product.getWeightGrams())
                .createdAt(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt())
                .categoryResponses(categoryResponses)
                .build();
    }
}
