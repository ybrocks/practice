package com.beyond.ordersystem.common.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class CommonErrorDto {
    private int status_code;
    private String error_message;
}
