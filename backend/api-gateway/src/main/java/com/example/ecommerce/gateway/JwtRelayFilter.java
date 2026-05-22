package com.example.ecommerce.gateway;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpMethod;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class JwtRelayFilter implements GlobalFilter, Ordered {
  private final SecretKey key;

  public JwtRelayFilter(@Value("${app.jwt.secret}") String secret) {
    this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
  }

  @Override
  public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
    String path = exchange.getRequest().getURI().getPath();
    if (exchange.getRequest().getMethod() == HttpMethod.OPTIONS
        || (exchange.getRequest().getMethod() == HttpMethod.GET && path.equals("/api/products"))
        || path.startsWith("/api/users/login")
        || path.startsWith("/api/users/register")
        || path.startsWith("/api/payments/webhook")
        || path.startsWith("/actuator")) {
      return chain.filter(exchange);
    }

    String auth = exchange.getRequest().getHeaders().getFirst("Authorization");
    if (auth == null || !auth.startsWith("Bearer ")) {
      exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
      return exchange.getResponse().setComplete();
    }

    try {
      Claims claims = Jwts.parser().verifyWith(key).build().parseSignedClaims(auth.substring(7)).getPayload();
      ServerHttpRequest request = exchange.getRequest().mutate()
          .header("X-User-Id", claims.getSubject())
          .header("X-User-Email", claims.get("email", String.class))
          .header("X-User-Role", claims.get("role", String.class))
          .build();
      return chain.filter(exchange.mutate().request(request).build());
    } catch (Exception ex) {
      exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
      return exchange.getResponse().setComplete();
    }
  }

  @Override
  public int getOrder() {
    return -100;
  }
}
