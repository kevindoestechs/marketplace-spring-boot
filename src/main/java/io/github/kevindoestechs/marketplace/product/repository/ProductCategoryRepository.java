package io.github.kevindoestechs.marketplace.product.repository;

import io.github.kevindoestechs.marketplace.entity.link.ProductCategory;
import io.github.kevindoestechs.marketplace.product.repository.projection.ProductCategoryRow;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductCategoryRepository extends JpaRepository<ProductCategory, ProductCategory.ProductCategoryId> {
    @Query(value = """
        SELECT *
        FROM product_category
        WHERE product_id = :productId
    """, nativeQuery = true)
    List<ProductCategory> findCategoriesByProductId(@Param("productId") Long productId);

    @Query(
        value = """
            SELECT 
                pc.product_id AS "productId",
                c.category_id AS "categoryId",
                c.name AS "categoryName"
            FROM product_category pc
            JOIN categories c ON pc.category_id = c.category_id
            WHERE pc.product_id IN (:productIds)
        """, nativeQuery = true
    )
    List<ProductCategoryRow> findCategoryRowsByProductIds(@Param("productIds") List<Long> productIds);
}
