package com.inventory.dto;

import java.util.List;

public record InventoryVerticalInfo(
        String code,
        String displayName,
        String description,
        String codePrefix,
        String unitLabel,
        List<String> suggestedCategories,
        long productCount
) {
}
