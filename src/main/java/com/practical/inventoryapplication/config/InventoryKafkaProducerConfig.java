package com.practical.inventoryapplication.config;

import com.practical.inventoryapplication.dto.event.InventoryReservationResultEvent;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.support.serializer.JacksonJsonSerializer;
import org.springframework.beans.factory.annotation.Value;
import java.util.HashMap;
import java.util.Map;

@Configuration
public class InventoryKafkaProducerConfig {

    @Bean
    public ProducerFactory<String, InventoryReservationResultEvent>
    inventoryResultProducerFactory(
            @Value("${spring.kafka.bootstrap-servers:localhost:9092}")
            String bootstrapServers) {

        Map<String, Object> properties = new HashMap<>();

        properties.put(
                "bootstrap.servers",
                bootstrapServers
        );

        return new DefaultKafkaProducerFactory<>(
                properties,
                new StringSerializer(),
                new JacksonJsonSerializer<InventoryReservationResultEvent>()
                        .noTypeInfo()
        );
    }

    @Bean
    public KafkaTemplate<String, InventoryReservationResultEvent>
    inventoryResultKafkaTemplate(
            ProducerFactory<String, InventoryReservationResultEvent>
                    inventoryResultProducerFactory) {

        return new KafkaTemplate<>(
                inventoryResultProducerFactory
        );
    }
}