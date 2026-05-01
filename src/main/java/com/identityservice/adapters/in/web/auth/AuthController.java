package com.identityservice.adapters.in.web.auth;

import com.identityservice.adapters.in.web.auth.dto.BootstrapSuperAdminRequest;
import com.identityservice.adapters.in.web.auth.dto.BootstrapSuperAdminResponse;
import com.identityservice.adapters.in.web.auth.dto.LoginRequest;
import com.identityservice.adapters.in.web.auth.dto.LoginResponse;
import com.identityservice.application.errors.UnauthorizedError;
import com.identityservice.application.usecases.auth.BootstrapSuperAdminUseCase;
import com.identityservice.application.usecases.auth.LoginUseCase;
import com.identityservice.config.AppProperties;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {
  private final LoginUseCase login;
  private final BootstrapSuperAdminUseCase bootstrap;
  private final AppProperties props;

  public AuthController(LoginUseCase login, BootstrapSuperAdminUseCase bootstrap, AppProperties props) {
    this.login = login;
    this.bootstrap = bootstrap;
    this.props = props;
  }

  @PostMapping("/login")
  public LoginResponse login(@RequestBody @Valid LoginRequest req) {
    var token = login.execute(req.email(), req.password());
    return new LoginResponse(token.accessToken(), token.tokenType(), token.expiresIn());
  }

  @PostMapping("/bootstrap/super-admin")
  public BootstrapSuperAdminResponse bootstrapSuperAdmin(
      @RequestBody @Valid BootstrapSuperAdminRequest req,
      @RequestHeader(value = "x-bootstrap-token", required = false) String token
  ) {
    String expected = props.security().bootstrapToken();
    if (expected == null || expected.isBlank() || token == null || !token.equals(expected)) {
      throw new UnauthorizedError("Invalid bootstrap token");
    }

    var user = bootstrap.execute(req.firstName(), req.lastName(), req.email(), req.password());
    return new BootstrapSuperAdminResponse(
        user.uuid(),
        user.companyId(),
        user.firstName(),
        user.lastName(),
        user.email(),
        user.createdAt(),
        user.updatedAt()
    );
  }
}

