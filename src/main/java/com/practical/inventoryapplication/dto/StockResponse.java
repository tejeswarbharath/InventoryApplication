package com.practical.inventoryapplication.dto;

public record StockResponse(
        Long productId,
        int availableQuantity,
        String itemLocation
) {}