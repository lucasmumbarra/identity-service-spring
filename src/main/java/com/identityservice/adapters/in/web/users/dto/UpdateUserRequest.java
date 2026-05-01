package com.identityservice.adapters.in.web.users.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public record UpdateUserRequest(
    String companyId,
    String firstName,
    String lastName,
    @Email String email,
    @Size(min = 6) String password,
    String personRegistrationNumber
) {}

