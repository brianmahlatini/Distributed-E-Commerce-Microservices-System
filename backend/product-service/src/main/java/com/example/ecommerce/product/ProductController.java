package com.example.ecommerce.product;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/products")
public class ProductController {
  private final ProductRepository products;
  private final StorageService storage;
  private final KafkaTemplate<String, String> kafka;
  private final ObjectMapper objectMapper;

  public ProductController(ProductRepository products, StorageService storage, KafkaTemplate<String, String> kafka, ObjectMapper objectMapper) {
    this.products = products;
    this.storage = storage;
    this.kafka = kafka;
    this.objectMapper = objectMapper;
  }

  @GetMapping
  public List<Product> all() {
    return products.findAll();
  }

  @GetMapping("/mine")
  public List<Product> mine(@RequestHeader("X-User-Id") String userId, @RequestHeader("X-User-Role") String role) {
    requireSellerOrAdmin(role);
    return products.findBySellerId(userId);
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public Product create(
      @RequestHeader("X-User-Id") String userId,
      @RequestHeader("X-User-Role") String role,
      @Valid @RequestBody CreateProductRequest request) {
    requireSellerOrAdmin(role);
    Product product = new Product();
    product.setSellerId(userId);
    product.setName(request.name());
    product.setDescription(request.description());
    product.setCategory(request.category());
    product.setPrice(request.price());
    Product saved = products.save(product);
    kafka.send("product.created", saved.getId(), writeEvent(new ProductCreatedEvent(saved.getId(), userId, request.initialStock())));
    return saved;
  }

  @PostMapping("/{id}/images")
  public Product uploadImage(
      @PathVariable String id,
      @RequestHeader("X-User-Id") String userId,
      @RequestHeader("X-User-Role") String role,
      @RequestParam("file") MultipartFile file) throws Exception {
    requireSellerOrAdmin(role);
    Product product = products.findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
    if (!"ADMIN".equals(role) && !product.getSellerId().equals(userId)) {
      throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only update your own products");
    }
    product.getImageUrls().add(storage.upload(file));
    return products.save(product);
  }

  private static void requireSellerOrAdmin(String role) {
    if (!"SELLER".equals(role) && !"ADMIN".equals(role)) {
      throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Seller access required");
    }
  }

  public record CreateProductRequest(
      @NotBlank String name,
      @NotBlank String description,
      @NotBlank String category,
      @NotNull @DecimalMin("0.01") BigDecimal price,
      @Min(0) int initialStock) {}

  public record ProductCreatedEvent(String productId, String sellerId, int initialStock) {}

  private String writeEvent(Object event) {
    try {
      return objectMapper.writeValueAsString(event);
    } catch (Exception ex) {
      throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not publish event");
    }
  }
}
