package com.identityservice.domain.model;

import java.time.Instant;

public record Company(
    String uuid,
    String companyId,
    String name,
    String companyRegistrationNumber,
    Instant createdAt,
    Instant updatedAt
) {}

