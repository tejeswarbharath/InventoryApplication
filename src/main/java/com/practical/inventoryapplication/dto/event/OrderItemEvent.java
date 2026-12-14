package com.practical.inventoryapplication.dto.event;

public record OrderItemEvent(
        Long productId,
        int quantity
) {
}