package com.example.ecommerce.inventory;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class ProductCreatedConsumer {
  private final InventoryRepository inventory;
  private final ObjectMapper objectMapper;

  public ProductCreatedConsumer(InventoryRepository inventory, ObjectMapper objectMapper) {
    this.inventory = inventory;
    this.objectMapper = objectMapper;
  }

  @KafkaListener(topics = "product.created", groupId = "inventory-service")
  public void onProductCreated(String payload) throws Exception {
    JsonNode json = objectMapper.readTree(payload);
    String productId = json.get("productId").asText();
    int initialStock = json.path("initialStock").asInt(0);
    inventory.findById(productId).orElseGet(() -> inventory.save(new InventoryItem(productId, initialStock)));
  }
}

