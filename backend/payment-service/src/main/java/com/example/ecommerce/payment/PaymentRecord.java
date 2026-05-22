package com.example.ecommerce.payment;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
public class PaymentRecord {
  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;
  private UUID orderId;
  private String buyerId;
  private BigDecimal amount;
  private String checkoutSessionId;
  @Column(length = 2048)
  private String checkoutUrl;
  @Enumerated(EnumType.STRING)
  private PaymentStatus status;
  private Instant createdAt = Instant.now();

  protected PaymentRecord() {}

  public PaymentRecord(UUID orderId, String buyerId, BigDecimal amount, PaymentStatus status) {
    this.orderId = orderId;
    this.buyerId = buyerId;
    this.amount = amount;
    this.status = status;
  }

  public UUID getId() { return id; }
  public UUID getOrderId() { return orderId; }
  public String getBuyerId() { return buyerId; }
  public BigDecimal getAmount() { return amount; }
  public String getCheckoutSessionId() { return checkoutSessionId; }
  public void setCheckoutSessionId(String checkoutSessionId) { this.checkoutSessionId = checkoutSessionId; }
  public String getCheckoutUrl() { return checkoutUrl; }
  public void setCheckoutUrl(String checkoutUrl) { this.checkoutUrl = checkoutUrl; }
  public PaymentStatus getStatus() { return status; }
  public void setStatus(PaymentStatus status) { this.status = status; }
  public Instant getCreatedAt() { return createdAt; }
}
