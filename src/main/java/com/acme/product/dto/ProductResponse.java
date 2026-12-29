package com.acme.product.dto;

import java.math.BigDecimal;

public record ProductResponse(
        Long id,
        String name,
        String description,
        String sku,
        BigDecimal price,
        Integer quantity,
        String imageUrl,
        String category
) {
}
