package com.identityservice.adapters.in.web.roles.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateRoleRequest(
    @NotBlank String name,
    String description
) {}

