package com.practical.inventoryapplication.service;

import com.practical.inventoryapplication.dto.StockRequest;
import com.practical.inventoryapplication.dto.StockResponse;
import com.practical.inventoryapplication.entity.InventoryItem;
import com.practical.inventoryapplication.repository.InventoryItemRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InventoryStockService {

    private final InventoryItemRepository repository;

    public InventoryStockService(InventoryItemRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public StockResponse setStock(
            Long productId,
            StockRequest request) {

        InventoryItem item = repository
                .findByProductIdForUpdate(productId)
                .orElseGet(InventoryItem::new);

        item.setProductId(productId);
        item.setAvailableQuantity(request.availableQuantity());
        item.setItemLocation(request.itemLocation());

        InventoryItem saved = repository.saveAndFlush(item);

        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public StockResponse getStock(Long productId) {

        InventoryItem item = repository.findByProductId(productId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Inventory not found for product: " + productId
                ));

        return toResponse(item);
    }

    private StockResponse toResponse(InventoryItem item) {

        return new StockResponse(
                item.getProductId(),
                item.getAvailableQuantity(),
                item.getItemLocation()
        );
    }
}