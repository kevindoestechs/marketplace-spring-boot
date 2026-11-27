package io.github.kevindoestechs.marketplace.entity.link;

import io.github.kevindoestechs.marketplace.entity.Category;
import io.github.kevindoestechs.marketplace.entity.Product;
import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;

@Builder
@Entity
@Table(name = "product_category")
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
public class ProductCategory {
    @EmbeddedId
    private ProductCategoryId id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("productId")
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("categoryId")
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @Embeddable
    @Setter
    @Getter
    @NoArgsConstructor
    @EqualsAndHashCode
    public static class ProductCategoryId implements Serializable {
        @Column(name = "product_id")
        private Long productId;
        @Column(name = "category_id")
        private Long categoryId;
    }
}
