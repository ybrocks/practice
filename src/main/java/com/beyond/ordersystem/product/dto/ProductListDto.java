package com.beyond.ordersystem.product.dto;

import com.beyond.ordersystem.product.domain.Product;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor
public class ProductListDto {
    private Long id;
    private String name;
    private Long price;
    private String category;
    private Integer stockQuantity;

    public static ProductListDto fromEntity(Product p) {
        return ProductListDto.builder()
                .id(p.getId())
                .name(p.getName())
                .price(p.getPrice())
                .category(p.getCategory())
                .stockQuantity(p.getStockQuantity())
                .build();
    }
}
