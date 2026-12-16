package com.practical.inventoryapplication.service;

import com.practical.inventoryapplication.dto.event.InventoryReleaseRequestedEvent;
import com.practical.inventoryapplication.dto.event.InventoryReleaseResultEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import java.util.concurrent.TimeUnit;

@Service
public class InventoryReleaseEventListener {

    private static final Logger log =
            LoggerFactory.getLogger(
                    InventoryReleaseEventListener.class
            );

    private static final String RESULT_TOPIC =
            "inventory-release-results-topic";

    private final InventoryReleaseService releaseService;

    private final KafkaTemplate<String, InventoryReleaseResultEvent>
            kafkaTemplate;

    public InventoryReleaseEventListener(
            InventoryReleaseService releaseService,
            KafkaTemplate<String, InventoryReleaseResultEvent>
                    inventoryReleaseResultKafkaTemplate) {

        this.releaseService = releaseService;
        this.kafkaTemplate = inventoryReleaseResultKafkaTemplate;
    }

    @KafkaListener(
            topics = "inventory-release-requests-topic",
            groupId = "inventory-release-request-group",
            containerFactory =
                    "inventoryReleaseRequestKafkaListenerContainerFactory"
    )
    public void consumeReleaseRequest(
            InventoryReleaseRequestedEvent event) throws Exception {

        log.info(
                "Inventory release requested. Order ID: {}",
                event.orderId()
        );

        InventoryReleaseResultEvent result =
                releaseService.releaseStock(event);

        log.info(
                "Inventory release decision. Order ID: {}, Status: {}",
                result.orderId(),
                result.status()
        );

        kafkaTemplate.send(
                RESULT_TOPIC,
                result.orderId().toString(),
                result
        ).get(10, TimeUnit.SECONDS);

        log.info(
                "Inventory release result published for Order: {}",
                result.orderId()
        );
    }
}