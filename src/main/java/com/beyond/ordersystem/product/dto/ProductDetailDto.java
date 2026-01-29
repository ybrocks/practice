package com.beyond.ordersystem.product.dto;

import com.beyond.ordersystem.product.domain.Product;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor
public class ProductDetailDto {
    private Long id;
    private String name;
    private Long price;
    private String category;
    private Integer stockQuantity;
    private String imageOriginalName;
    private String imageStoredPath;

    public static ProductDetailDto fromEntity(Product p) {
        return ProductDetailDto.builder()
                .id(p.getId())
                .name(p.getName())
                .price(p.getPrice())
                .category(p.getCategory())
                .stockQuantity(p.getStockQuantity())
                .imageOriginalName(p.getImageOriginalName())
                .imageStoredPath(p.getImageStoredPath())
                .build();
    }
}
