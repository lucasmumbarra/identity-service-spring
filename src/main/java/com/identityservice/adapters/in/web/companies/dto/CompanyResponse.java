package com.identityservice.adapters.in.web.companies.dto;

import java.time.Instant;

public record CompanyResponse(
    String uuid,
    String companyId,
    String name,
    String companyRegistrationNumber,
    Instant createdAt,
    Instant updatedAt
) {}

