package com.identityservice.adapters.in.web.companies.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateCompanyRequest(
    @NotBlank String companyId,
    @NotBlank String name,
    @NotBlank String companyRegistrationNumber,
    @Valid DefaultCompanyUser defaultUser
) {
  public record DefaultCompanyUser(
      @NotBlank String firstName,
      @NotBlank String lastName,
      @NotBlank String email,
      @NotBlank @Size(min = 6) String password
  ) {}
}

