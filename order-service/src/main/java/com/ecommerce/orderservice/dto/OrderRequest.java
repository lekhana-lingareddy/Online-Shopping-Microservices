package com.ecommerce.orderservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record OrderRequest(
        @NotNull(message = "User ID is required")
        Long userId,

        @NotNull(message = "Product ID is required")
        Long productId,

        @Positive(message = "Quantity must be greater than zero")
        int quantity,

        @NotBlank(message = "Payment method is required (e.g., UPI, CREDIT_CARD, DEBIT_CARD, NET_BANKING, COD, WALLET)")
        String paymentMethod,

        Boolean simulatePaymentFailure
) {
}
