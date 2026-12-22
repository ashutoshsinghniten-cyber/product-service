package com.acme.product.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * Inbound payload from order-service when an order is placed for a product.
 * customerId is used to look up the buyer's email for the low-stock alert.
 */
public record ReserveStockRequest(
        @NotNull Long customerId,
        @NotNull @Min(1) Integer quantity
) {
}
