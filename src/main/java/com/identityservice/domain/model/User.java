package com.identityservice.domain.model;

import java.time.Instant;

public record User(
    String uuid,
    String companyId,
    String firstName,
    String lastName,
    String email,
    Instant createdAt,
    Instant updatedAt
) {}

