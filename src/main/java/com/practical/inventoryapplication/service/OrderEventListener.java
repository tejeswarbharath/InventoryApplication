package com.practical.inventoryapplication.service;

import com.practical.inventoryapplication.dto.event.OrderCreatedEvent;
import com.practical.inventoryapplication.dto.event.InventoryReservationResultEvent;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.concurrent.TimeUnit;

@Service
public class OrderEventListener {

    private static final Logger log =
            LoggerFactory.getLogger(OrderEventListener.class);

    private static final String RESULT_TOPIC =
            "inventory-reservation-results-topic";

    private final InventoryReservationService reservationService;

    private final KafkaTemplate<String, InventoryReservationResultEvent>
            kafkaTemplate;

    public OrderEventListener(
            InventoryReservationService reservationService,
            KafkaTemplate<String, InventoryReservationResultEvent>
                    inventoryResultKafkaTemplate) {

        this.reservationService = reservationService;

        this.kafkaTemplate = inventoryResultKafkaTemplate;
    }

    @KafkaListener(
            topics = "orders-lifecycle-topic",
            groupId = "inventory-group"
    )
    public void consumeOrderEvent(OrderCreatedEvent event)
            throws Exception {

        log.info(
                "Received OrderCreatedEvent. Order ID: {}",
                event.orderId()
        );

        // Service transaction commits before this method continues.

        InventoryReservationResultEvent result =
                reservationService.reserveStock(event);

        log.info(
                "Inventory decision for Order {}: {}",
                result.orderId(),
                result.status()
        );

        // Publish the response back to Order Service.
        kafkaTemplate.send(
                RESULT_TOPIC,
                result.orderId().toString(),
                result
        ).get(10, TimeUnit.SECONDS);

        log.info(
                "Inventory response published. Order ID: {}, Status: {}",
                result.orderId(),
                result.status()
        );
    }
}