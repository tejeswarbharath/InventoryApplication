package com.practical.inventoryapplication.service;

import com.practical.inventoryapplication.dto.event.InventoryReleaseRequestedEvent;
import com.practical.inventoryapplication.dto.event.InventoryReleaseResultEvent;
import com.practical.inventoryapplication.entity.InventoryItem;
import com.practical.inventoryapplication.entity.ReservationStatus;
import com.practical.inventoryapplication.entity.StockReservation;
import com.practical.inventoryapplication.repository.InventoryItemRepository;
import com.practical.inventoryapplication.repository.StockReservationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.*;

@Service
public class InventoryReleaseService {

    private final StockReservationRepository reservationRepository;

    private final InventoryItemRepository inventoryRepository;

    public InventoryReleaseService(
            StockReservationRepository reservationRepository,
            InventoryItemRepository inventoryRepository) {

        this.reservationRepository = reservationRepository;
        this.inventoryRepository = inventoryRepository;
    }

    @Transactional
    public InventoryReleaseResultEvent releaseStock(
            InventoryReleaseRequestedEvent event) {

        // STEP 1: Lock reservations belonging to the order.

        List<StockReservation> reservations =
                reservationRepository.findByOrderIdForUpdate(
                        event.orderId()
                );

        if (reservations.isEmpty()) {

            return result(
                    event,
                    "FAILED",
                    "No stock reservations found for order "
                            + event.orderId()
            );
        }

        // STEP 2: Find reservations that are still active.

        List<StockReservation> activeReservations =
                reservations.stream()
                        .filter(reservation ->
                                reservation.getStatus()
                                        == ReservationStatus.RESERVED
                        )
                        .toList();

        // STEP 3: Handle duplicate release requests.

        if (activeReservations.isEmpty()) {

            boolean allReleased = reservations.stream()
                    .allMatch(reservation ->
                            reservation.getStatus()
                                    == ReservationStatus.RELEASED
                    );

            if (allReleased) {
                return result(
                        event,
                        "RELEASED",
                        "Inventory was already released"
                );
            }

            return result(
                    event,
                    "FAILED",
                    "Reservation records are in an unexpected state"
            );
        }

        // STEP 4: Lock affected inventory rows.

        List<Long> productIds = activeReservations.stream()
                .map(StockReservation::getProductId)
                .distinct()
                .sorted()
                .toList();

        List<InventoryItem> inventoryItems =
                inventoryRepository.findAllForUpdate(productIds);

        Map<Long, InventoryItem> inventoryMap = new HashMap<>();

        for (InventoryItem item : inventoryItems) {
            inventoryMap.put(item.getProductId(), item);
        }

        // STEP 5: Validate all stock records before changing anything.

        for (Long productId : productIds) {

            if (!inventoryMap.containsKey(productId)) {
                throw new IllegalStateException(
                        "Inventory record missing for product "
                                + productId
                );
            }
        }

        // STEP 6: Restore stock and mark reservations RELEASED.

        for (StockReservation reservation : activeReservations) {

            InventoryItem inventory =
                    inventoryMap.get(reservation.getProductId());

            int restoredQuantity = Math.addExact(
                    inventory.getAvailableQuantity(),
                    reservation.getQuantity()
            );

            inventory.setAvailableQuantity(restoredQuantity);

            reservation.setStatus(ReservationStatus.RELEASED);
        }

        // STEP 7: Persist all changes in one database transaction.

        inventoryRepository.saveAll(inventoryItems);

        reservationRepository.saveAll(activeReservations);

        return result(
                event,
                "RELEASED",
                "Stock successfully released"
        );
    }

    private InventoryReleaseResultEvent result(
            InventoryReleaseRequestedEvent event,
            String status,
            String reason) {

        return new InventoryReleaseResultEvent(
                event.eventId(),
                1,
                event.orderId(),
                status,
                reason,
                Instant.now()
        );
    }
}