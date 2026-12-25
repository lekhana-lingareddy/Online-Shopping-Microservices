package com.ecommerce.orderservice.dto;

public record PaymentResponseDto(
        Long id,
        Long orderId,
        Long userId,
        double amount,
        String paymentMethod,
        String transactionReference,
        String status,
        String message
) {
}
