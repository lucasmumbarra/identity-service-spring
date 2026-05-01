package com.identityservice.adapters.in.web.users.dto;

import java.time.Instant;

public record UserResponse(
    String uuid,
    String companyId,
    String firstName,
    String lastName,
    String email,
    Instant createdAt,
    Instant updatedAt
) {}

