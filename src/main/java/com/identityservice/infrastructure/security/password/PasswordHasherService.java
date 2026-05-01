package com.identityservice.infrastructure.security.password;

import de.mkammerer.argon2.Argon2;
import de.mkammerer.argon2.Argon2Factory;
import org.springframework.stereotype.Service;

@Service
public class PasswordHasherService {
  private final Argon2 argon2 = Argon2Factory.create(Argon2Factory.Argon2Types.ARGON2id);

  public String hash(String password) {
    // Mirrors Nest defaults: memoryCost=19456 KiB, timeCost=2, parallelism=1
    return argon2.hash(2, 19456, 1, password.toCharArray());
  }

  public boolean verify(String hash, String password) {
    return argon2.verify(hash, password.toCharArray());
  }
}

