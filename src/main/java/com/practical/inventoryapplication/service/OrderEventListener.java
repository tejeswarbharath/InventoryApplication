package com.practical.inventoryapplication.service;

import com.practical.inventoryapplication.dto.event.OrderCreatedEvent;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class OrderEventListener {

    @KafkaListener(
            topics = "orders-lifecycle-topic",
            groupId = "inventory-group"
    )
    public void consumeOrderEvent(OrderCreatedEvent event) {

        System.out.println(
                "Received Order ID: " + event.orderId()
        );

        event.items().forEach(item -> {

            System.out.println(
                    "Product ID: " + item.productId()
            );

            System.out.println(
                    "Requested quantity: " + item.quantity()
            );

        });
    }
}