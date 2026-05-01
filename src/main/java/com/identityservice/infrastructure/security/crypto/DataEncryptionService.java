package com.identityservice.infrastructure.security.crypto;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.identityservice.config.AppProperties;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Map;
import javax.crypto.Cipher;
import javax.crypto.Mac;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.stereotype.Service;

@Service
public class DataEncryptionService {
  private static final SecureRandom RANDOM = new SecureRandom();
  private static final int IV_BYTES = 12;
  private static final int TAG_BYTES = 16;

  private final ObjectMapper mapper = new ObjectMapper();
  private final SecretKey aesKey;
  private final SecretKey hmacKey;

  public DataEncryptionService(AppProperties props) {
    byte[] key = Base64.getDecoder().decode(required(props.crypto().dataEncryptionKey(), "DATA_ENCRYPTION_KEY"));
    if (key.length != 32) throw new IllegalStateException("DATA_ENCRYPTION_KEY must be 32 bytes base64 (AES-256 key)");
    this.aesKey = new SecretKeySpec(key, "AES");

    byte[] hmac = Base64.getDecoder().decode(required(props.crypto().dataEncryptionHmacKey(), "DATA_ENCRYPTION_HMAC_KEY"));
    if (hmac.length != 32) throw new IllegalStateException("DATA_ENCRYPTION_HMAC_KEY must be 32 bytes base64");
    this.hmacKey = new SecretKeySpec(hmac, "HmacSHA256");
  }

  public String encrypt(String plaintext) {
    try {
      byte[] iv = new byte[IV_BYTES];
      RANDOM.nextBytes(iv);

      Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
      cipher.init(Cipher.ENCRYPT_MODE, aesKey, new GCMParameterSpec(TAG_BYTES * 8, iv));

      byte[] ctAndTag = cipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8));
      int ctLen = ctAndTag.length - TAG_BYTES;
      byte[] ct = new byte[ctLen];
      byte[] tag = new byte[TAG_BYTES];
      System.arraycopy(ctAndTag, 0, ct, 0, ctLen);
      System.arraycopy(ctAndTag, ctLen, tag, 0, TAG_BYTES);

      Map<String, Object> payload = Map.of(
          "v", 1,
          "iv", Base64.getEncoder().encodeToString(iv),
          "ct", Base64.getEncoder().encodeToString(ct),
          "tag", Base64.getEncoder().encodeToString(tag)
      );

      byte[] json = mapper.writeValueAsBytes(payload);
      return Base64.getEncoder().encodeToString(json);
    } catch (Exception e) {
      throw new IllegalStateException("Encrypt failed", e);
    }
  }

  @SuppressWarnings("unchecked")
  public String decrypt(String payloadB64) {
    try {
      byte[] json = Base64.getDecoder().decode(payloadB64);
      Map<String, Object> payload = mapper.readValue(json, Map.class);
      Object v = payload.get("v");
      if (!(v instanceof Number) || ((Number) v).intValue() != 1) throw new IllegalStateException("Unsupported encrypted payload version");

      byte[] iv = Base64.getDecoder().decode((String) payload.get("iv"));
      byte[] ct = Base64.getDecoder().decode((String) payload.get("ct"));
      byte[] tag = Base64.getDecoder().decode((String) payload.get("tag"));
      if (iv.length != IV_BYTES) throw new IllegalStateException("Invalid IV length");
      if (tag.length != TAG_BYTES) throw new IllegalStateException("Invalid tag length");

      byte[] ctAndTag = new byte[ct.length + tag.length];
      System.arraycopy(ct, 0, ctAndTag, 0, ct.length);
      System.arraycopy(tag, 0, ctAndTag, ct.length, tag.length);

      Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
      cipher.init(Cipher.DECRYPT_MODE, aesKey, new GCMParameterSpec(TAG_BYTES * 8, iv));
      byte[] pt = cipher.doFinal(ctAndTag);
      return new String(pt, StandardCharsets.UTF_8);
    } catch (Exception e) {
      throw new IllegalStateException("Decrypt failed", e);
    }
  }

  public String hashDeterministic(String value) {
    try {
      String normalized = value == null ? "" : value.trim();
      Mac mac = Mac.getInstance("HmacSHA256");
      mac.init(hmacKey);
      byte[] digest = mac.doFinal(normalized.getBytes(StandardCharsets.UTF_8));
      return Base64.getUrlEncoder().withoutPadding().encodeToString(digest);
    } catch (GeneralSecurityException e) {
      throw new IllegalStateException("HMAC failed", e);
    }
  }

  private static String required(String v, String name) {
    if (v == null || v.isBlank()) throw new IllegalStateException("Missing " + name);
    return v;
  }
}

