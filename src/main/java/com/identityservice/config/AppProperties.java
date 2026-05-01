package com.identityservice.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties(prefix = "app")
public record AppProperties(
    Security security,
    Crypto crypto
) {
  public record Security(
      Jwt jwt,
      String bootstrapToken
  ) {}

  public record Jwt(
      String secret,
      @DefaultValue("15m") String expiresIn
  ) {}

  public record Crypto(
      String dataEncryptionKey,
      String dataEncryptionHmacKey
  ) {}
}

