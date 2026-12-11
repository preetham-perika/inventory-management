package com.inventory.dto;

import java.util.List;

public record PublicOverviewResponse(
        long totalOrganizations,
        long totalProducts,
        long totalUnits,
        List<InventoryVerticalInfo> verticals,
        List<ProductResponse> featuredProducts
) {
}
