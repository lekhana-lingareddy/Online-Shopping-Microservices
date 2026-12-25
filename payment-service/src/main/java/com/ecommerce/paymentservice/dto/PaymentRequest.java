package com.ecommerce.paymentservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * Request payload for simulated payment processing.
 * Set simulateFailure=true only to test failed payment flows.
 */
public record PaymentRequest(
        @NotNull(message = "Order ID is required")
        Long orderId,

        @NotNull(message = "User ID is required")
        Long userId,

        @Positive(message = "Payment amount must be greater than zero")
        double amount,

        @NotBlank(message = "Payment method is required (e.g., UPI, CREDIT_CARD, DEBIT_CARD, NET_BANKING, COD, WALLET)")
        String paymentMethod,

        Boolean simulateFailure
) {
}
