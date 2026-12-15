package com.practical.inventoryapplication.repository;

import com.practical.inventoryapplication.entity.InventoryOrderDecision;

import org.springframework.data.jpa.repository.JpaRepository;

public interface InventoryOrderDecisionRepository
        extends JpaRepository<InventoryOrderDecision, Long> {
}