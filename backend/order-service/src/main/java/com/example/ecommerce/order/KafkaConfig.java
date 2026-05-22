package com.example.ecommerce.order;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {
  @Bean NewTopic orderCreatedTopic() { return TopicBuilder.name("order.created").partitions(3).replicas(1).build(); }
  @Bean NewTopic paymentSucceededTopic() { return TopicBuilder.name("payment.succeeded").partitions(3).replicas(1).build(); }
  @Bean NewTopic paymentFailedTopic() { return TopicBuilder.name("payment.failed").partitions(3).replicas(1).build(); }
}

