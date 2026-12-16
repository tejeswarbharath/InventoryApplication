package com.practical.inventoryapplication.dto.event;

import java.time.Instant;
import java.util.UUID;

public record InventoryReleaseResultEvent(
        UUID correlationId,
        int eventVersion,
        Long orderId,
        String status,
        String reason,
        Instant occurredAt
) {}