package com.identityservice.adapters.in.web.roles.dto;

import java.time.Instant;

public record RoleResponse(
    String uuid,
    String name,
    String description,
    Instant createdAt,
    Instant updatedAt
) {}

