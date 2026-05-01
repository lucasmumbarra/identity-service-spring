package com.identityservice.domain.model;

import java.time.Instant;

public record Teacher(
    String uuid,
    String userUuid,
    String subject,
    Instant createdAt,
    Instant updatedAt
) {}

