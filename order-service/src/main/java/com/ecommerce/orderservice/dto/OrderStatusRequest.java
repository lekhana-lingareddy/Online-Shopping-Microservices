package com.ecommerce.orderservice.dto;

import jakarta.validation.constraints.NotBlank;

public record OrderStatusRequest(
        @NotBlank(message = "Status is required")
        String status
) {
}
