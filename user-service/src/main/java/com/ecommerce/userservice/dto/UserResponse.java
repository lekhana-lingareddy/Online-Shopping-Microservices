package com.ecommerce.userservice.dto;

import java.time.LocalDateTime;

public record UserResponse(
        Long id,
        String fullName,
        String email,
        String phone,
        String address,
        String role,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
