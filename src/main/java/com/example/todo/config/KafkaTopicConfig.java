package com.example.todo.config;

import com.example.todo.messaging.TaskEventProducer;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

/**
 * Tworzy topic Kafki przy starcie aplikacji (Spring wykrywa beany NewTopic
 * i zakłada brakujące topici przez KafkaAdmin).
 */
@Configuration
public class KafkaTopicConfig {

    @Bean
    public NewTopic taskEventsTopic() {
        return TopicBuilder.name(TaskEventProducer.TOPIC)
                .partitions(1)
                .replicas(1)
                .build();
    }
}
