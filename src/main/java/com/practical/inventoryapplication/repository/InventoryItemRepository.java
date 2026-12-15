package com.practical.inventoryapplication.repository;

import com.practical.inventoryapplication.entity.InventoryItem;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface InventoryItemRepository
        extends JpaRepository<InventoryItem, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT i
        FROM InventoryItem i
        WHERE i.productId IN :productIds
        ORDER BY i.productId
    """)
    List<InventoryItem> findAllForUpdate(
            @Param("productIds") Collection<Long> productIds
    );

    Optional<InventoryItem> findByProductId(Long productId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT i
        FROM InventoryItem i
        WHERE i.productId = :productId
    """)
    Optional<InventoryItem> findByProductIdForUpdate(
            @Param("productId") Long productId
    );
}