package com.beyond.ordersystem.ordering.dto;

import com.beyond.ordersystem.ordering.domain.Ordering;
import com.beyond.ordersystem.ordering.domain.OrderingStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Builder
@AllArgsConstructor
public class OrderingListDto {
    private Long id;
    private String memberEmail;
    private OrderingStatus status;
    private Long totalPrice;
    private LocalDateTime createdTime;
    private List<OrderItemDto> orderItems;

    public static OrderingListDto fromEntity(Ordering ordering) {
        return OrderingListDto.builder()
                .id(ordering.getId())
                .memberEmail(ordering.getMember().getEmail())
                .status(ordering.getStatus())
                .totalPrice(ordering.getTotalPrice())
                .createdTime(ordering.getCreatedTime())
                .orderItems(ordering.getOrderItems().stream().map(OrderItemDto::fromEntity).toList())
                .build();
    }
}
