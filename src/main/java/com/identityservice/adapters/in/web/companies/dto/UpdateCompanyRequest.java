package com.identityservice.adapters.in.web.companies.dto;

public record UpdateCompanyRequest(
    String companyId,
    String name,
    String companyRegistrationNumber
) {}

