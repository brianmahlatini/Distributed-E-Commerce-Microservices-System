package com.example.ecommerce.product;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {
  @Bean
  NewTopic productCreatedTopic() {
    return TopicBuilder.name("product.created").partitions(3).replicas(1).build();
  }
}
