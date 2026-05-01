package com.identityservice.adapters.in.web.security;

import java.util.List;

public record JwtPayload(
    String sub,
    String email,
    List<String> roles,
    String companyId
) {}

