package com.inventory.dto;

import java.math.BigDecimal;

public record InventorySummaryResponse(
        long totalProducts,
        long totalUnits,
        BigDecimal totalStockValue,
        long lowStockCount,
        long outOfStockCount
) {
}
