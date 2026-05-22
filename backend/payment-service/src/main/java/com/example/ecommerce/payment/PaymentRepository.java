package com.example.ecommerce.payment;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepository extends JpaRepository<PaymentRecord, UUID> {
  Optional<PaymentRecord> findByCheckoutSessionId(String checkoutSessionId);
  Optional<PaymentRecord> findByOrderId(UUID orderId);
}
