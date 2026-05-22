package com.example.ecommerce.user;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/users")
public class UserController {
  private final UserRepository users;
  private final PasswordEncoder passwordEncoder;
  private final JwtService jwtService;

  public UserController(UserRepository users, PasswordEncoder passwordEncoder, JwtService jwtService) {
    this.users = users;
    this.passwordEncoder = passwordEncoder;
    this.jwtService = jwtService;
  }

  @PostMapping("/register")
  public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
    String email = request.email().trim().toLowerCase(Locale.ROOT);
    if (users.existsByEmailIgnoreCase(email)) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");
    }

    AppUser user = new AppUser();
    user.setEmail(email);
    user.setName(request.name().trim());
    user.setPasswordHash(passwordEncoder.encode(request.password()));
    UserRole requestedRole = request.role() == null ? UserRole.BUYER : request.role();
    user.setRole(users.count() == 0 ? UserRole.ADMIN : requestedRole);
    users.save(user);
    return AuthResponse.from(user, jwtService.createToken(user));
  }

  @PostMapping("/login")
  public AuthResponse login(@Valid @RequestBody LoginRequest request) {
    AppUser user = users.findByEmailIgnoreCase(request.email())
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));
    if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
      throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
    }
    return AuthResponse.from(user, jwtService.createToken(user));
  }

  @GetMapping("/me")
  public UserSummary me(@RequestHeader("X-User-Id") UUID userId) {
    return users.findById(userId).map(UserSummary::from)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
  }

  @GetMapping
  public List<UserSummary> all(@RequestHeader("X-User-Role") String role) {
    requireAdmin(role);
    return users.findAll().stream().map(UserSummary::from).toList();
  }

  private static void requireAdmin(String role) {
    if (!UserRole.ADMIN.name().equals(role)) {
      throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Admin access required");
    }
  }

  public record RegisterRequest(@NotBlank String name, @Email String email, @NotBlank String password, UserRole role) {}
  public record LoginRequest(@Email String email, @NotBlank String password) {}
  public record UserSummary(UUID id, String name, String email, UserRole role) {
    static UserSummary from(AppUser user) {
      return new UserSummary(user.getId(), user.getName(), user.getEmail(), user.getRole());
    }
  }
  public record AuthResponse(String token, UserSummary user) {
    static AuthResponse from(AppUser user, String token) {
      return new AuthResponse(token, UserSummary.from(user));
    }
  }
}
