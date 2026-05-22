package com.example.ecommerce.order;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "orders")
public class OrderRecord {
  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;
  private String buyerId;
  @Enumerated(EnumType.STRING)
  private OrderStatus status = OrderStatus.PENDING_PAYMENT;
  private BigDecimal total;
  private Instant createdAt = Instant.now();
  @ElementCollection
  @CollectionTable(name = "order_lines")
  private List<OrderLine> items = new ArrayList<>();

  public UUID getId() { return id; }
  public String getBuyerId() { return buyerId; }
  public void setBuyerId(String buyerId) { this.buyerId = buyerId; }
  public OrderStatus getStatus() { return status; }
  public void setStatus(OrderStatus status) { this.status = status; }
  public BigDecimal getTotal() { return total; }
  public void setTotal(BigDecimal total) { this.total = total; }
  public Instant getCreatedAt() { return createdAt; }
  public List<OrderLine> getItems() { return items; }
}

