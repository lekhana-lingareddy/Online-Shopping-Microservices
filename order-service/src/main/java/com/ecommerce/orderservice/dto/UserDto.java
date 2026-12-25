package com.ecommerce.orderservice.dto;

public record UserDto(
        Long id,
        String fullName,
        String email,
        String phone,
        String address,
        String role
) {
}
