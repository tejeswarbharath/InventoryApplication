package com.practical.inventoryapplication.dto;

import com.practical.inventoryapplication.entity.InventoryItem;

import java.util.List;

public class OrderRequest {
    private List<InventoryItem> items;

    // Getters and Setters
    public List<InventoryItem> getItems() { return items; }
    public void setItems(List<InventoryItem> items) { this.items = items; }
}
