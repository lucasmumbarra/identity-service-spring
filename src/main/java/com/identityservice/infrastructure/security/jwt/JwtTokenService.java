package com.identityservice.infrastructure.security.jwt;

import com.identityservice.adapters.in.web.security.JwtPayload;
import com.identityservice.config.AppProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Map;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.stereotype.Service;

@Service
public class JwtTokenService {
  private final SecretKey key;
  private final Duration expiresIn;
  private final String expiresInRaw;

  public JwtTokenService(AppProperties props) {
    String secret = props.security().jwt().secret();
    if (secret == null || secret.isBlank()) throw new IllegalStateException("Missing JWT_SECRET");
    // Keep behavior close to NestJS: accept arbitrary string secrets.
    // JJWT's Keys.hmacShaKeyFor enforces RFC 7518 minimum key length, but the original
    // NestJS stack accepts any string secret; using SecretKeySpec preserves compatibility.
    this.key = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
    this.expiresInRaw = props.security().jwt().expiresIn();
    this.expiresIn = parseDuration(this.expiresInRaw);
  }

  public String sign(Map<String, Object> claims) {
    Instant now = Instant.now();
    Instant exp = now.plus(expiresIn);
    return Jwts.builder()
        .setClaims(claims)
        .setIssuedAt(Date.from(now))
        .setExpiration(Date.from(exp))
        .signWith(key, SignatureAlgorithm.HS256)
        .compact();
  }

  public JwtPayload parseAndValidate(String token) {
    Claims claims = Jwts.parser()
        .verifyWith(key)
        .build()
        .parseSignedClaims(token)
        .getPayload();

    String sub = claims.getSubject();
    String email = claims.get("email", String.class);
    @SuppressWarnings("unchecked")
    List<String> roles = (List<String>) claims.get("roles", List.class);
    String companyId = claims.get("companyId", String.class);
    return new JwtPayload(sub, email, roles, companyId);
  }

  public Duration getExpiresIn() {
    return expiresIn;
  }

  public String getExpiresInRaw() {
    return expiresInRaw;
  }

  private static Duration parseDuration(String value) {
    // Supports Nest-like values such as "15m", "1h", "30s"
    if (value == null || value.isBlank()) return Duration.ofMinutes(15);
    String v = value.trim().toLowerCase();
    char unit = v.charAt(v.length() - 1);
    long n = Long.parseLong(v.substring(0, v.length() - 1));
    return switch (unit) {
      case 's' -> Duration.ofSeconds(n);
      case 'm' -> Duration.ofMinutes(n);
      case 'h' -> Duration.ofHours(n);
      case 'd' -> Duration.ofDays(n);
      default -> throw new IllegalArgumentException("Unsupported duration: " + value);
    };
  }
}

