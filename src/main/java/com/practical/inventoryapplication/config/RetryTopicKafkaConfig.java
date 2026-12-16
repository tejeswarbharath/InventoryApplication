package com.practical.inventoryapplication.config;

import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.serializer.JacksonJsonSerializer;
import org.apache.kafka.clients.producer.ProducerConfig;
import java.util.HashMap;
import java.util.Map;

@Configuration
public class RetryTopicKafkaConfig {

    @Bean
    public KafkaTemplate<String, Object>
    defaultRetryTopicKafkaTemplate() {

        Map<String, Object> properties = new HashMap<>();

        properties.put(
                ProducerConfig.BOOTSTRAP_SERVERS_CONFIG,
                "localhost:9092"
        );

        properties.put(
                ProducerConfig.ACKS_CONFIG,
                "all"
        );

        properties.put(
                ProducerConfig.ENABLE_IDEMPOTENCE_CONFIG,
                true
        );

        var producerFactory =
                new DefaultKafkaProducerFactory<String, Object>(
                        properties,
                        new StringSerializer(),
                        new JacksonJsonSerializer<Object>()
                                .noTypeInfo()
                );

        return new KafkaTemplate<>(producerFactory);
    }
}