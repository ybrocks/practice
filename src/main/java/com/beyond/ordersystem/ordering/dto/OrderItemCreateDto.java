package com.beyond.ordersystem.ordering.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;

@Getter
public class OrderItemCreateDto {
    @NotNull
    private Long productId;

    @NotNull
    @Min(value = 1, message = "productCount must be at least 1")
    private Integer productCount;
}
