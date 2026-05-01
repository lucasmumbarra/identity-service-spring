package com.identityservice.application.usecases.auth;

import com.identityservice.application.errors.UnauthorizedError;
import com.identityservice.domain.ports.AuthRepository;
import com.identityservice.infrastructure.security.jwt.JwtTokenService;
import com.identityservice.infrastructure.security.password.PasswordHasherService;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class LoginUseCase {
  private final AuthRepository authRepo;
  private final JwtTokenService jwt;
  private final PasswordHasherService passwordHasher;

  public LoginUseCase(AuthRepository authRepo, JwtTokenService jwt, PasswordHasherService passwordHasher) {
    this.authRepo = authRepo;
    this.jwt = jwt;
    this.passwordHasher = passwordHasher;
  }

  public AccessToken execute(String email, String password) {
    String normalized = email.trim().toLowerCase();
    var user = authRepo.findUserForLoginByEmail(normalized).orElseThrow(() -> new UnauthorizedError("Invalid credentials"));

    boolean ok = passwordHasher.verify(user.passwordHash(), password);
    if (!ok) throw new UnauthorizedError("Invalid credentials");

    String accessToken = jwt.sign(Map.of(
        "sub", user.uuid(),
        "email", user.email(),
        "roles", user.roles(),
        "companyId", user.companyId() == null ? null : user.companyId()
    ));

    return new AccessToken(accessToken, "Bearer", jwt.getExpiresInRaw());
  }

  public record AccessToken(String accessToken, String tokenType, String expiresIn) {}
}

