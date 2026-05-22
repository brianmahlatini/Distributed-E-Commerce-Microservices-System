package com.example.ecommerce.inventory;

import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {
  private final InventoryRepository inventory;

  public InventoryController(InventoryRepository inventory) {
    this.inventory = inventory;
  }

  @GetMapping("/{productId}")
  public InventoryItem byProduct(@PathVariable String productId) {
    return inventory.findById(productId).orElse(new InventoryItem(productId, 0));
  }

  @PostMapping
  public InventoryItem setStock(@RequestHeader("X-User-Role") String role, @Valid @RequestBody SetStockRequest request) {
    requireSellerOrAdmin(role);
    InventoryItem item = inventory.findById(request.productId()).orElse(new InventoryItem(request.productId(), 0));
    item.setAvailable(request.available());
    return inventory.save(item);
  }

  @PostMapping("/reserve")
  @Transactional
  public ReservationResponse reserve(@Valid @RequestBody ReserveRequest request) {
    for (ReserveLine line : request.items()) {
      InventoryItem item = inventory.findById(line.productId())
          .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT, "Missing inventory for " + line.productId()));
      try {
        item.reserve(line.quantity());
      } catch (IllegalStateException ex) {
        throw new ResponseStatusException(HttpStatus.CONFLICT, ex.getMessage());
      }
    }
    return new ReservationResponse(true);
  }

  private static void requireSellerOrAdmin(String role) {
    if (!"SELLER".equals(role) && !"ADMIN".equals(role)) {
      throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Seller access required");
    }
  }

  public record SetStockRequest(@NotBlank String productId, @Min(0) int available) {}
  public record ReserveLine(@NotBlank String productId, @Min(1) int quantity) {}
  public record ReserveRequest(List<ReserveLine> items) {}
  public record ReservationResponse(boolean reserved) {}
}

