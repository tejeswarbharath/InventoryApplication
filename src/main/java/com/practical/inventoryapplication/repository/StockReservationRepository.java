package com.practical.inventoryapplication.repository;

import com.practical.inventoryapplication.entity.StockReservation;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface StockReservationRepository
        extends JpaRepository<StockReservation, Long> {

    List<StockReservation> findByOrderId(Long orderId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT r
        FROM StockReservation r
        WHERE r.orderId = :orderId
        ORDER BY r.productId
    """)
    List<StockReservation> findByOrderIdForUpdate(
            @Param("orderId") Long orderId
    );
}