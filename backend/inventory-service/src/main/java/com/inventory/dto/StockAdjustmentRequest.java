package com.inventory.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

public record StockAdjustmentRequest(
        @Min(value = 1, message = "Amount must be at least 1")
        int amount,

        @Size(max = 255, message = "Note must be at most 255 characters")
        String note
) {
}
