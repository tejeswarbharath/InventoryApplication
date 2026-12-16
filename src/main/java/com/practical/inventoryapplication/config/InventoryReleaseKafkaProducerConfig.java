package com.practical.inventoryapplication.config;

import com.practical.inventoryapplication.dto.event.InventoryReleaseResultEvent;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.support.serializer.JacksonJsonSerializer;
import java.util.HashMap;
import java.util.Map;

@Configuration
public class InventoryReleaseKafkaProducerConfig {

    @Bean
    public ProducerFactory<String, InventoryReleaseResultEvent>
    inventoryReleaseResultProducerFactory() {

        Map<String, Object> properties = new HashMap<>();

        properties.put(
                "bootstrap.servers",
                "localhost:9092"
        );

        return new DefaultKafkaProducerFactory<>(
                properties,
                new StringSerializer(),
                new JacksonJsonSerializer<InventoryReleaseResultEvent>()
                        .noTypeInfo()
        );
    }

    @Bean
    public KafkaTemplate<String, InventoryReleaseResultEvent>
    inventoryReleaseResultKafkaTemplate() {

        return new KafkaTemplate<>(
                inventoryReleaseResultProducerFactory()
        );
    }
}