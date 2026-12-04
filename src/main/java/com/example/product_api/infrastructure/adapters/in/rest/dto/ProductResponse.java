package com.example.product_api.infrastructure.adapters.in.rest.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ProductResponse(
        Long id,
        String name,
        String description,
        BigDecimal price,
        Integer stock,
        String imageBlobName,
        Boolean active,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
