package com.inventory.dto;

import com.inventory.model.InventoryType;
import com.inventory.model.Product;
import java.math.BigDecimal;
import java.time.Instant;

public record ProductResponse(
        Long id,
        String productCode,
        String name,
        String category,
        InventoryType inventoryType,
        String inventoryTypeLabel,
        String ownerName,
        String ownerEmail,
        String organizationName,
        BigDecimal unitPrice,
        int quantity,
        int reorderLevel,
        BigDecimal stockValue,
        boolean lowStock,
        Instant createdAt,
        Instant updatedAt
) {
    public static ProductResponse from(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getProductCode(),
                product.getName(),
                product.getCategory(),
                product.getInventoryType(),
                product.getInventoryType().getDisplayName(),
                product.getOwner().getFullName(),
                product.getOwner().getEmail(),
                product.getOwner().getOrganizationName(),
                product.getUnitPrice(),
                product.getQuantity(),
                product.getReorderLevel(),
                product.stockValue(),
                product.isLowStock(),
                product.getCreatedAt(),
                product.getUpdatedAt()
        );
    }
}
