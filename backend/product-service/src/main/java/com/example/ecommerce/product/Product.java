package com.example.ecommerce.product;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("products")
public class Product {
  @Id
  private String id;
  private String sellerId;
  private String name;
  private String description;
  private String category;
  private BigDecimal price;
  private List<String> imageUrls = new ArrayList<>();
  private Instant createdAt = Instant.now();

  public String getId() { return id; }
  public String getSellerId() { return sellerId; }
  public void setSellerId(String sellerId) { this.sellerId = sellerId; }
  public String getName() { return name; }
  public void setName(String name) { this.name = name; }
  public String getDescription() { return description; }
  public void setDescription(String description) { this.description = description; }
  public String getCategory() { return category; }
  public void setCategory(String category) { this.category = category; }
  public BigDecimal getPrice() { return price; }
  public void setPrice(BigDecimal price) { this.price = price; }
  public List<String> getImageUrls() { return imageUrls; }
  public Instant getCreatedAt() { return createdAt; }
}

