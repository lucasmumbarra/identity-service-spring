package com.identityservice.adapters.in.web.auth.dto;

import java.time.Instant;

public record BootstrapSuperAdminResponse(
    String uuid,
    String companyId,
    String firstName,
    String lastName,
    String email,
    Instant createdAt,
    Instant updatedAt
) {}

