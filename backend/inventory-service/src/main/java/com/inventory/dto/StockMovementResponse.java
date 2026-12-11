package com.inventory.dto;

import com.inventory.model.InventoryType;
import com.inventory.model.MovementType;
import com.inventory.model.StockMovement;
import java.time.Instant;

public record StockMovementResponse(
        Long id,
        String productCode,
        String productName,
        InventoryType inventoryType,
        String ownerEmail,
        String organizationName,
        MovementType type,
        int quantityDelta,
        int resultingQuantity,
        String note,
        Instant createdAt
) {
    public static StockMovementResponse from(StockMovement movement) {
        return new StockMovementResponse(
                movement.getId(),
                movement.getProduct().getProductCode(),
                movement.getProduct().getName(),
                movement.getProduct().getInventoryType(),
                movement.getProduct().getOwner().getEmail(),
                movement.getProduct().getOwner().getOrganizationName(),
                movement.getType(),
                movement.getQuantityDelta(),
                movement.getResultingQuantity(),
                movement.getNote(),
                movement.getCreatedAt()
        );
    }
}
