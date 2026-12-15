package com.practical.inventoryapplication.service;

import com.practical.inventoryapplication.dto.event.*;
import com.practical.inventoryapplication.entity.*;
import com.practical.inventoryapplication.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.*;

@Service
public class InventoryReservationService {

    private final InventoryItemRepository inventoryRepository;

    private final InventoryOrderDecisionRepository decisionRepository;

    private final StockReservationRepository reservationRepository;

    public InventoryReservationService(
            InventoryItemRepository inventoryRepository,
            InventoryOrderDecisionRepository decisionRepository,
            StockReservationRepository reservationRepository) {

        this.inventoryRepository = inventoryRepository;
        this.decisionRepository = decisionRepository;
        this.reservationRepository = reservationRepository;
    }

    @Transactional
    public InventoryReservationResultEvent reserveStock(
            OrderCreatedEvent event) {

        // STEP 1: Check whether this order was already processed.

        Optional<InventoryOrderDecision> existingDecision =
                decisionRepository.findById(event.orderId());

        if (existingDecision.isPresent()) {

            // Duplicate Kafka event: do not deduct stock again.

            return toResult(existingDecision.get());
        }

        // STEP 2: Validate and aggregate requested quantities.

        if (event.items() == null || event.items().isEmpty()) {
            throw new IllegalArgumentException(
                    "Order contains no items"
            );
        }

        Map<Long, Integer> requestedQuantities = new TreeMap<>();

        for (OrderItemEvent item : event.items()) {

            if (item.productId() == null || item.quantity() <= 0) {
                throw new IllegalArgumentException(
                        "Invalid product or quantity in order event"
                );
            }

            requestedQuantities.merge(
                    item.productId(),
                    item.quantity(),
                    Math::addExact
            );
        }

        List<Long> productIds =
                new ArrayList<>(requestedQuantities.keySet());

        // STEP 3: Lock all requested inventory rows.

        List<InventoryItem> inventoryItems =
                inventoryRepository.findAllForUpdate(productIds);

        Map<Long, InventoryItem> inventoryMap = new HashMap<>();

        for (InventoryItem item : inventoryItems) {
            inventoryMap.put(item.getProductId(), item);
        }

        // STEP 4: Validate availability of ALL requested products.

        String rejectionReason = null;

        for (Map.Entry<Long, Integer> requested :
                requestedQuantities.entrySet()) {

            Long productId = requested.getKey();

            int requiredQuantity = requested.getValue();

            InventoryItem inventory = inventoryMap.get(productId);

            if (inventory == null) {

                rejectionReason =
                        "Product not found in inventory: " + productId;

                break;
            }

            if (inventory.getAvailableQuantity() < requiredQuantity) {

                rejectionReason =
                        "Insufficient stock for product " + productId
                                + ". Available: "
                                + inventory.getAvailableQuantity()
                                + ", Requested: " + requiredQuantity;

                break;
            }
        }

        // STEP 5: If any item fails, reject the complete reservation.

        if (rejectionReason != null) {

            return saveDecision(
                    event,
                    ReservationStatus.REJECTED,
                    rejectionReason
            );
        }

        // STEP 6: All products are available.
        // Deduct quantities while the database row locks are held.

        List<StockReservation> reservations = new ArrayList<>();

        Instant now = Instant.now();

        for (Map.Entry<Long, Integer> requested :
                requestedQuantities.entrySet()) {

            Long productId = requested.getKey();

            int quantity = requested.getValue();

            InventoryItem inventory = inventoryMap.get(productId);

            inventory.setAvailableQuantity(
                    inventory.getAvailableQuantity() - quantity
            );

            // Create reservation record.

            StockReservation reservation = new StockReservation();

            reservation.setOrderId(event.orderId());

            reservation.setProductId(productId);

            reservation.setQuantity(quantity);

            reservation.setStatus(ReservationStatus.RESERVED);

            reservation.setReservedAt(now);

            reservations.add(reservation);
        }

        // STEP 7: Persist updated inventory and reservations.

        inventoryRepository.saveAll(inventoryItems);

        reservationRepository.saveAll(reservations);

        // STEP 8: Record the final decision for idempotency.

        return saveDecision(
                event,
                ReservationStatus.RESERVED,
                null
        );
    }

    private InventoryReservationResultEvent saveDecision(
            OrderCreatedEvent event,
            ReservationStatus status,
            String reason) {

        InventoryOrderDecision decision =
                new InventoryOrderDecision();

        decision.setOrderId(event.orderId());

        decision.setEventId(event.eventId());

        decision.setStatus(status);

        decision.setReason(reason);

        decision.setProcessedAt(Instant.now());

        decisionRepository.save(decision);

        return toResult(decision);
    }

    private InventoryReservationResultEvent toResult(
            InventoryOrderDecision decision) {

        return new InventoryReservationResultEvent(

                decision.getEventId(),

                1,

                decision.getOrderId(),

                decision.getStatus().name(),

                decision.getReason(),

                decision.getProcessedAt()

        );
    }
}