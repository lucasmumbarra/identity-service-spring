package com.identityservice.domain.model;

import java.time.Instant;

public record Role(
    String uuid,
    String name,
    String description,
    Instant createdAt,
    Instant updatedAt
) {}

