package com.apipulse.backend.config;

import java.util.HashMap;
import java.util.Map;

import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.support.serializer.JsonSerializer;

import com.apipulse.backend.dto.ApiEventMessage;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

@Configuration
public class KafkaConfig {

        @Bean
        public NewTopic apiEventsTopic() {
                return TopicBuilder.name("api-events")
                                .partitions(1)
                                .replicas(1)
                                .build();
        }

        @Bean
        public ProducerFactory<String, ApiEventMessage> producerFactory() {

                Map<String, Object> config = new HashMap<>();

                config.put(
                                ProducerConfig.BOOTSTRAP_SERVERS_CONFIG,
                                "localhost:9092");

                config.put(
                                ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG,
                                StringSerializer.class);

                config.put(
                                ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG,
                                JsonSerializer.class);

                JsonSerializer<ApiEventMessage> serializer = new JsonSerializer<>(objectMapper());

                return new DefaultKafkaProducerFactory<>(
                                config,
                                new StringSerializer(),
                                serializer);
        }

        @Bean
        public KafkaTemplate<String, ApiEventMessage> kafkaTemplate() {
                return new KafkaTemplate<>(producerFactory());
        }

        @Bean
        public ObjectMapper objectMapper() {
                return new ObjectMapper()
                                .registerModule(new JavaTimeModule());
        }
}