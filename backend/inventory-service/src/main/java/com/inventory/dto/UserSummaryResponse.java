package com.inventory.dto;

import com.inventory.model.InventoryType;
import com.inventory.model.Role;
import com.inventory.model.UserAccount;
import java.time.Instant;

public record UserSummaryResponse(
        Long id,
        String fullName,
        String email,
        String organizationName,
        Role role,
        InventoryType inventoryType,
        String inventoryTypeLabel,
        Instant createdAt
) {
    public static UserSummaryResponse from(UserAccount user) {
        return new UserSummaryResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getOrganizationName(),
                user.getRole(),
                user.getInventoryType(),
                user.getInventoryType().getDisplayName(),
                user.getCreatedAt()
        );
    }
}
