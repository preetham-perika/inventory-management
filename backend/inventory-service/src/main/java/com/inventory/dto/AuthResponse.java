package com.inventory.dto;

public record AuthResponse(
        String token,
        UserSummaryResponse user,
        String emailNotificationStatus
) {
}
