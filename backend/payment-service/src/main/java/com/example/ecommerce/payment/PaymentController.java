package com.example.ecommerce.payment;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.stripe.Stripe;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.model.Event;
import com.stripe.model.checkout.Session;
import com.stripe.net.Webhook;
import com.stripe.param.checkout.SessionCreateParams;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {
  private final PaymentRepository payments;
  private final KafkaTemplate<String, String> kafka;
  private final ObjectMapper objectMapper;
  private final String webhookSecret;
  private final String successUrl;
  private final String cancelUrl;

  public PaymentController(
      PaymentRepository payments,
      KafkaTemplate<String, String> kafka,
      ObjectMapper objectMapper,
      @Value("${stripe.secret-key}") String secretKey,
      @Value("${stripe.webhook-secret}") String webhookSecret,
      @Value("${stripe.success-url}") String successUrl,
      @Value("${stripe.cancel-url}") String cancelUrl) {
    this.payments = payments;
    this.kafka = kafka;
    this.objectMapper = objectMapper;
    this.webhookSecret = webhookSecret;
    this.successUrl = successUrl;
    this.cancelUrl = cancelUrl;
    Stripe.apiKey = secretKey;
  }

  @GetMapping
  public List<PaymentRecord> all(@RequestHeader("X-User-Role") String role) {
    if (!"ADMIN".equals(role)) {
      throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Admin access required");
    }
    return payments.findAll();
  }

  @PostMapping("/checkout")
  public CheckoutResponse checkout(@Valid @RequestBody CheckoutRequest request) {
    try {
      SessionCreateParams.Builder params = SessionCreateParams.builder()
          .setMode(SessionCreateParams.Mode.PAYMENT)
          .setSuccessUrl(successUrl + "?payment=success&orderId=" + request.orderId())
          .setCancelUrl(cancelUrl + "?payment=cancelled&orderId=" + request.orderId())
          .putMetadata("orderId", request.orderId().toString())
          .putMetadata("buyerId", request.buyerId());

      request.items().forEach(item -> params.addLineItem(SessionCreateParams.LineItem.builder()
          .setQuantity((long) item.quantity())
          .setPriceData(SessionCreateParams.LineItem.PriceData.builder()
              .setCurrency("usd")
              .setUnitAmount(toCents(item.unitPrice()))
              .setProductData(SessionCreateParams.LineItem.PriceData.ProductData.builder()
                  .setName(item.productName())
                  .addAllImage(stripeImages(item.imageUrl()))
                  .build())
              .build())
          .build()));

      Session session = Session.create(params.build());
      PaymentRecord payment = payments.findByOrderId(request.orderId())
          .orElse(new PaymentRecord(request.orderId(), request.buyerId(), request.total(), PaymentStatus.PENDING));
      payment.setCheckoutSessionId(session.getId());
      payment.setCheckoutUrl(session.getUrl());
      payment.setStatus(PaymentStatus.PENDING);
      payments.save(payment);
      return new CheckoutResponse(session.getId(), session.getUrl());
    } catch (Exception ex) {
      throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Stripe checkout creation failed");
    }
  }

  @PostMapping("/webhook")
  public WebhookResponse webhook(@RequestBody String payload, @RequestHeader("Stripe-Signature") String signature) {
    try {
      Event event = Webhook.constructEvent(payload, signature, webhookSecret);
      if ("checkout.session.completed".equals(event.getType())) {
        Session session = (Session) event.getDataObjectDeserializer().getObject()
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Missing session payload"));
        markPayment(session, PaymentStatus.SUCCEEDED);
      }
      if ("checkout.session.expired".equals(event.getType()) || "checkout.session.async_payment_failed".equals(event.getType())) {
        Session session = (Session) event.getDataObjectDeserializer().getObject()
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Missing session payload"));
        markPayment(session, PaymentStatus.FAILED);
      }
      return new WebhookResponse(true);
    } catch (SignatureVerificationException ex) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid Stripe webhook signature");
    }
  }

  private void markPayment(Session session, PaymentStatus status) {
    UUID orderId = UUID.fromString(session.getMetadata().get("orderId"));
    PaymentRecord payment = payments.findByCheckoutSessionId(session.getId())
        .orElseGet(() -> new PaymentRecord(orderId, session.getMetadata().get("buyerId"), BigDecimal.ZERO, PaymentStatus.PENDING));
    payment.setCheckoutSessionId(session.getId());
    payment.setStatus(status);
    payments.save(payment);
    String topic = status == PaymentStatus.SUCCEEDED ? "payment.succeeded" : "payment.failed";
    kafka.send(topic, orderId.toString(), writeEvent(new PaymentEvent(orderId, status.name())));
  }

  private long toCents(BigDecimal amount) {
    return amount.multiply(BigDecimal.valueOf(100)).setScale(0, RoundingMode.HALF_UP).longValueExact();
  }

  private List<String> stripeImages(String imageUrl) {
    if (imageUrl == null || imageUrl.isBlank() || imageUrl.contains("localhost")) {
      return List.of();
    }
    return List.of(imageUrl);
  }

  private String writeEvent(Object event) {
    try {
      return objectMapper.writeValueAsString(event);
    } catch (Exception ex) {
      throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not publish payment event");
    }
  }

  public record CheckoutRequest(UUID orderId, @NotBlank String buyerId, @NotNull @DecimalMin("0.01") BigDecimal total, List<CheckoutLine> items) {}
  public record CheckoutLine(@NotBlank String productId, @NotBlank String productName, String imageUrl, @NotNull @DecimalMin("0.01") BigDecimal unitPrice, @Min(1) int quantity) {}
  public record CheckoutResponse(String checkoutSessionId, String checkoutUrl) {}
  public record WebhookResponse(boolean received) {}
  public record PaymentEvent(UUID orderId, String status) {}
}
