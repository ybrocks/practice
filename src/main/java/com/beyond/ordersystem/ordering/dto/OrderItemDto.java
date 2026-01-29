package com.beyond.ordersystem.ordering.dto;

import com.beyond.ordersystem.ordering.domain.OrderItem;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor
public class OrderItemDto {
    private Long productId;
    private String productName;
    private Long orderPrice;
    private Integer productCount;

    public static OrderItemDto fromEntity(OrderItem item) {
        return OrderItemDto.builder()
                .productId(item.getProduct().getId())
                .productName(item.getProduct().getName())
                .orderPrice(item.getOrderPrice())
                .productCount(item.getProductCount())
                .build();
    }
}
