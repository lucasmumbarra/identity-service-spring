package com.identityservice.adapters.in.web.teachers.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateTeacherRequest(
    @NotBlank String userUuid,
    @NotBlank String subject
) {}

