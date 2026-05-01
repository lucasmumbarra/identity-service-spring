package com.identityservice.domain.ports;

import java.util.List;
import java.util.Optional;

public interface AuthRepository {
  record UserForLogin(
      String uuid,
      String email,
      String passwordHash,
      List<String> roles,
      String companyId
  ) {}

  Optional<UserForLogin> findUserForLoginByEmail(String email);
}

