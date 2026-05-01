package com.identityservice.adapters.in.web.common;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record PaginationParams(
    @Min(0) Integer skip,
    @Min(1) @Max(100) Integer take
) {}

