package com.example.ecommerce.inventory;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Version;

@Entity
public class InventoryItem {
  @Id
  private String productId;
  private int available;
  private int reserved;
  @Version
  private long version;

  protected InventoryItem() {}

  public InventoryItem(String productId, int available) {
    this.productId = productId;
    this.available = Math.max(available, 0);
  }

  public String getProductId() { return productId; }
  public int getAvailable() { return available; }
  public int getReserved() { return reserved; }
  public void setAvailable(int available) { this.available = Math.max(available, 0); }
  public void reserve(int quantity) {
    if (quantity <= 0 || available < quantity) {
      throw new IllegalStateException("Insufficient stock");
    }
    available -= quantity;
    reserved += quantity;
  }
}

