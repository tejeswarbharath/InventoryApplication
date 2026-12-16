package com.practical.inventoryapplication.service;

import com.practical.inventoryapplication.dto.event.OrderCreatedEvent;
import com.practical.inventoryapplication.dto.event.InventoryReservationResultEvent;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.concurrent.TimeUnit;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.annotation.BackOff;
import org.springframework.kafka.annotation.DltHandler;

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

    @RetryableTopic(
            attempts = "4",
            backOff = @BackOff(
                    delay = 1000,
                    multiplier = 2.0,
                    maxDelay = 10000
            ),
            kafkaTemplate = "defaultRetryTopicKafkaTemplate",
            dltTopicSuffix = "-dlt"
    )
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

        InventoryReservationResultEvent result =
                reservationService.reserveStock(event);

        kafkaTemplate.send(
                "inventory-reservation-results-topic",
                result.orderId().toString(),
                result
        ).get(10, TimeUnit.SECONDS);

        log.info(
                "Inventory response published. Order ID: {}, Status: {}",
                result.orderId(),
                result.status()
        );
    }

    @DltHandler
    public void handleDeadLetterEvent(OrderCreatedEvent event) {

        log.error(
                "Order event moved to DLT. Order ID: {}",
                event.orderId()
        );

        // Production improvement:
        // Persist failure details and alert operations.
        // Do not silently discard the failed business event.
    }
}