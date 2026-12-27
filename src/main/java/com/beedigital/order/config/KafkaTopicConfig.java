package com.beedigital.order.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

// Au démarrage, Spring crée le topic dans Kafka s'il n'existe pas encore
@Configuration
public class KafkaTopicConfig {

    @Bean
    public NewTopic orderEventsTopic(@Value("${app.kafka.topic-orders}") String topicName) {
        return TopicBuilder.name(topicName)
                .partitions(3)      // 3 partitions : permet jusqu'à 3 consumers en parallèle dans un groupe
                .replicas(1)        // 1 seule copie : nous n'avons qu'un broker
                .build();
    }
}
