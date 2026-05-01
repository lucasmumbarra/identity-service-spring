package com.identityservice.adapters.in.web.teachers.dto;

import java.time.Instant;

public record TeacherResponse(
    String uuid,
    String userUuid,
    String subject,
    Instant createdAt,
    Instant updatedAt
) {}

