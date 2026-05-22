package com.example.ecommerce.order;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
  private final OrderRepository orders;
  private final WebClient.Builder webClient;
  private final KafkaTemplate<String, String> kafka;
  private final ObjectMapper objectMapper;

  public OrderController(OrderRepository orders, WebClient.Builder webClient, KafkaTemplate<String, String> kafka, ObjectMapper objectMapper) {
    this.orders = orders;
    this.webClient = webClient;
    this.kafka = kafka;
    this.objectMapper = objectMapper;
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public CheckoutOrderResponse create(@RequestHeader("X-User-Id") String buyerId, @RequestHeader("X-User-Role") String role, @Valid @RequestBody CreateOrderRequest request) {
    if (!"BUYER".equals(role) && !"ADMIN".equals(role)) {
      throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Buyer access required");
    }
    reserveInventory(request.items());

    OrderRecord order = new OrderRecord();
    order.setBuyerId(buyerId);
    request.items().forEach(item -> order.getItems().add(new OrderLine(item.productId(), item.productName(), item.imageUrl(), item.unitPrice(), item.quantity())));
    order.setTotal(order.getItems().stream()
        .map(item -> item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
        .reduce(BigDecimal.ZERO, BigDecimal::add));
    OrderRecord saved = orders.save(order);
    kafka.send("order.created", saved.getId().toString(), writeEvent(new OrderCreatedEvent(saved.getId(), buyerId, saved.getTotal())));
    StripeCheckoutResponse checkout = createStripeCheckout(saved, buyerId);
    return new CheckoutOrderResponse(saved, checkout.checkoutSessionId(), checkout.checkoutUrl());
  }

  @GetMapping("/mine")
  public List<OrderRecord> mine(@RequestHeader("X-User-Id") String buyerId) {
    return orders.findByBuyerId(buyerId);
  }

  @GetMapping
  public List<OrderRecord> all(@RequestHeader("X-User-Role") String role) {
    if (!"ADMIN".equals(role)) {
      throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Admin access required");
    }
    return orders.findAll();
  }

  private void reserveInventory(List<CreateOrderLine> lines) {
    try {
      webClient.build()
          .post()
          .uri("http://INVENTORY-SERVICE/api/inventory/reserve")
          .bodyValue(new ReserveRequest(lines.stream().map(line -> new ReserveLine(line.productId(), line.quantity())).toList()))
          .retrieve()
          .bodyToMono(String.class)
          .block();
    } catch (Exception ex) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "Inventory reservation failed");
    }
  }

  private StripeCheckoutResponse createStripeCheckout(OrderRecord order, String buyerId) {
    try {
      return webClient.build()
          .post()
          .uri("http://PAYMENT-SERVICE/api/payments/checkout")
          .bodyValue(new StripeCheckoutRequest(
              order.getId(),
              buyerId,
              order.getTotal(),
              order.getItems().stream()
                  .map(item -> new StripeCheckoutLine(item.getProductId(), item.getProductName(), item.getImageUrl(), item.getUnitPrice(), item.getQuantity()))
                  .toList()))
          .retrieve()
          .bodyToMono(StripeCheckoutResponse.class)
          .block();
    } catch (Exception ex) {
      order.setStatus(OrderStatus.CANCELLED);
      orders.save(order);
      throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Stripe checkout could not be created");
    }
  }

  private String writeEvent(Object event) {
    try {
      return objectMapper.writeValueAsString(event);
    } catch (Exception ex) {
      throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not publish order event");
    }
  }

  public record CreateOrderRequest(List<CreateOrderLine> items) {}
  public record CreateOrderLine(@NotBlank String productId, @NotBlank String productName, String imageUrl, @NotNull @DecimalMin("0.01") BigDecimal unitPrice, @Min(1) int quantity) {}
  public record ReserveRequest(List<ReserveLine> items) {}
  public record ReserveLine(String productId, int quantity) {}
  public record OrderCreatedEvent(UUID orderId, String buyerId, BigDecimal total) {}
  public record StripeCheckoutRequest(UUID orderId, String buyerId, BigDecimal total, List<StripeCheckoutLine> items) {}
  public record StripeCheckoutLine(String productId, String productName, String imageUrl, BigDecimal unitPrice, int quantity) {}
  public record StripeCheckoutResponse(String checkoutSessionId, String checkoutUrl) {}
  public record CheckoutOrderResponse(OrderRecord order, String checkoutSessionId, String checkoutUrl) {}
}
