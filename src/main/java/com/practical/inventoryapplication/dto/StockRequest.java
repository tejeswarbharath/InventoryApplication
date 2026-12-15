package com.practical.inventoryapplication.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;

public record StockRequest(

        @PositiveOrZero
        int availableQuantity,

        @NotBlank
        String itemLocation

) {}