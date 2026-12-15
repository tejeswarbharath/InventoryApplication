package com.practical.inventoryapplication.controller;

import com.practical.inventoryapplication.dto.StockRequest;
import com.practical.inventoryapplication.dto.StockResponse;
import com.practical.inventoryapplication.service.InventoryStockService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/inventory/stock")
public class InventoryStockController {

    private final InventoryStockService inventoryStockService;

    public InventoryStockController(
            InventoryStockService inventoryStockService) {

        this.inventoryStockService = inventoryStockService;
    }

    @PutMapping("/{productId}")
    public ResponseEntity<StockResponse> setStock(
            @PathVariable Long productId,
            @Valid @RequestBody StockRequest request) {

        return ResponseEntity.ok(
                inventoryStockService.setStock(productId, request)
        );
    }

    @GetMapping("/{productId}")
    public ResponseEntity<StockResponse> getStock(
            @PathVariable Long productId) {

        return ResponseEntity.ok(
                inventoryStockService.getStock(productId)
        );
    }
}