package io.github.kevindoestechs.marketplace.product.repository;

import io.github.kevindoestechs.marketplace.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    @Query(
        value = """
            SELECT *
            FROM products
            WHERE lower(name) LIKE :productName
        """, nativeQuery = true)
    List<Product> findProductByName(@Param("productName") String categoryName);

    @Query(
        value = """
            SELECT DISTINCT p.*
            FROM products p
            JOIN product_category pc ON p.product_id = pc.product_id
            JOIN categories c ON pc.category_id = c.category_id
            WHERE c.category_id = :categoryId
        """, nativeQuery = true)
    List<Product> findProductsByCategoryId(@Param("categoryId") Long categoryId);

    @Query(
        value = """
            SELECT *
            FROM products
            ORDER BY products_id
        """,
        countQuery = """
            SELECT COUNT(*)
            FROM products
        """, nativeQuery = true
    )
    Page<Product> findProductsPage(Pageable pageable);
}
