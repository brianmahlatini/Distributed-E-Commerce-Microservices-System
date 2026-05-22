package com.example.ecommerce.order;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<OrderRecord, UUID> {
  List<OrderRecord> findByBuyerId(String buyerId);
}

