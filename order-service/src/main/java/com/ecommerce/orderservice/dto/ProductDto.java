package com.ecommerce.orderservice.dto;

public record ProductDto(
        Long id,
        String name,
        String description,
        double price,
        int quantity,
        String category
) {
}
