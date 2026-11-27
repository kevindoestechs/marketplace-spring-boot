package io.github.kevindoestechs.marketplace.product.repository.projection;

public interface ProductCategoryRow {
    Long getProductId();
    Long getCategoryId();
    String getCategoryName();
}
