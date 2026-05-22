package com.example.ecommerce.order;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.UUID;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class PaymentEventConsumer {
  private final OrderRepository orders;
  private final ObjectMapper objectMapper;

  public PaymentEventConsumer(OrderRepository orders, ObjectMapper objectMapper) {
    this.orders = orders;
    this.objectMapper = objectMapper;
  }

  @KafkaListener(topics = "payment.succeeded", groupId = "order-service")
  public void onPaymentSucceeded(String payload) throws Exception {
    update(payload, OrderStatus.CONFIRMED);
  }

  @KafkaListener(topics = "payment.failed", groupId = "order-service")
  public void onPaymentFailed(String payload) throws Exception {
    update(payload, OrderStatus.CANCELLED);
  }

  private void update(String payload, OrderStatus status) throws Exception {
    JsonNode json = objectMapper.readTree(payload);
    UUID orderId = UUID.fromString(json.get("orderId").asText());
    orders.findById(orderId).ifPresent(order -> {
      order.setStatus(status);
      orders.save(order);
    });
  }
}

