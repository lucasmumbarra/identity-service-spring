package com.identityservice.adapters.in.web.security;

import com.identityservice.application.errors.UnauthorizedError;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class Authz {
  private Authz() {}

  public static JwtPayload requirePayload() {
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    if (auth == null || !(auth.getPrincipal() instanceof JwtPayload p)) {
      throw new UnauthorizedError("Unauthorized");
    }
    return p;
  }

  public static void requireAnyRole(String... roles) {
    JwtPayload p = requirePayload();
    List<String> userRoles = p.roles() == null ? List.of() : p.roles();
    for (String r : roles) {
      if (userRoles.contains(r)) return;
    }
    throw new UnauthorizedError("Unauthorized");
  }
}

