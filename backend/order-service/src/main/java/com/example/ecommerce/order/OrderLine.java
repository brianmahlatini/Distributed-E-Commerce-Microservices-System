package com.example.ecommerce.order;

import jakarta.persistence.Embeddable;
import java.math.BigDecimal;

@Embeddable
public class OrderLine {
  private String productId;
  private String productName;
  private String imageUrl;
  private BigDecimal unitPrice;
  private int quantity;

  protected OrderLine() {}

  public OrderLine(String productId, String productName, String imageUrl, BigDecimal unitPrice, int quantity) {
    this.productId = productId;
    this.productName = productName;
    this.imageUrl = imageUrl;
    this.unitPrice = unitPrice;
    this.quantity = quantity;
  }

  public String getProductId() { return productId; }
  public String getProductName() { return productName; }
  public String getImageUrl() { return imageUrl; }
  public BigDecimal getUnitPrice() { return unitPrice; }
  public int getQuantity() { return quantity; }
}
