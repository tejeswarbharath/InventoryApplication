package com.practical.inventoryapplication.config;

import com.practical.inventoryapplication.dto.event.InventoryReleaseRequestedEvent;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.support.serializer.JacksonJsonDeserializer;
import java.util.HashMap;
import java.util.Map;

@Configuration
public class InventoryReleaseKafkaConsumerConfig {

    @Bean
    public ConsumerFactory<String, InventoryReleaseRequestedEvent>
    inventoryReleaseRequestConsumerFactory(
            @Value("${spring.kafka.bootstrap-servers:localhost:9092}")
            String bootstrapServers) {

        Map<String, Object> properties = new HashMap<>();

        properties.put(
                ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG,
                bootstrapServers
        );

        properties.put(
                ConsumerConfig.GROUP_ID_CONFIG,
                "inventory-release-request-group"
        );

        properties.put(
                ConsumerConfig.AUTO_OFFSET_RESET_CONFIG,
                "earliest"
        );

        return new DefaultKafkaConsumerFactory<>(
                properties,
                new StringDeserializer(),
                new JacksonJsonDeserializer<>(
                        InventoryReleaseRequestedEvent.class
                ).ignoreTypeHeaders()
        );
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<
            String, InventoryReleaseRequestedEvent>
    inventoryReleaseRequestKafkaListenerContainerFactory(
            ConsumerFactory<String, InventoryReleaseRequestedEvent>
                    inventoryReleaseRequestConsumerFactory) {

        var factory =
                new ConcurrentKafkaListenerContainerFactory<
                        String, InventoryReleaseRequestedEvent>();

        factory.setConsumerFactory(
                inventoryReleaseRequestConsumerFactory
        );

        return factory;
    }
}