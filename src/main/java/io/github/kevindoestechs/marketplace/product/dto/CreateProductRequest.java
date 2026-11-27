package io.github.kevindoestechs.marketplace.product.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreateProductRequest {
    @NotBlank(message = "Name must be filled")
    @Size(min = 3, max = 75, message = "Product name must be 3 to 75 characters")
    private String name;

    @NotNull(message = "Price must be filled")
    @Positive(message = "Price has to be larger than 0")
    @Digits(integer = 8, fraction = 2, message = "Price has maximum 8 number digits and 2 decimal places")
    private BigDecimal price;

    @NotBlank(message = "Description must be filled")
    @Size(max = 1000, message = "Description must be under 1000 characters")
    private String description;

    @NotNull(message = "Stock quantity must be filled")
    @PositiveOrZero(message = "Stock quantity can't be negative")
    private Integer stockQuantity;

    @NotNull(message = "Weight must be filled")
    @PositiveOrZero(message = "Weight can't be negative")
    @Digits(integer = 10, fraction = 2, message = "Weight has maximum 8 number digits and 2 decimal places")
    private BigDecimal weightGrams;

    @NotEmpty(message = "At least one category is required")
    private List<@NotNull @Positive Long> categoryIds;
}
