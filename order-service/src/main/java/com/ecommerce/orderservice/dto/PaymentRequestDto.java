package com.ecommerce.orderservice.dto;

public record PaymentRequestDto(
        Long orderId,
        Long userId,
        double amount,
        String paymentMethod,
        Boolean simulateFailure
) {
}
