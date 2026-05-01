package com.identityservice.adapters.in.web.auth.dto;

public record LoginResponse(
    String accessToken,
    String tokenType,
    String expiresIn
) {}

