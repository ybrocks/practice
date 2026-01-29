package com.beyond.ordersystem.product.domain;

import com.beyond.ordersystem.common.BaseTimeEntity;
import jakarta.persistence.*;
import lombok.*;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
public class Product extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private Long price;

    @Column(nullable = false)
    private String category;

    @Column(nullable = false)
    private Integer stockQuantity;

    private String imageOriginalName;
    private String imageStoredPath;

    public void decreaseStock(int count) {
        if (count <= 0) {
            throw new IllegalArgumentException("productCount must be positive");
        }
        if (this.stockQuantity < count) {
            throw new IllegalArgumentException("not enough stock");
        }
        this.stockQuantity -= count;
    }
}
