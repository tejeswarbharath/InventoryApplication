package com.practical.inventoryapplication.repository;

import com.practical.inventoryapplication.entity.StockReservation;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StockReservationRepository
        extends JpaRepository<StockReservation, Long> {

    List<StockReservation> findByOrderId(Long orderId);
}