package com.identityservice.adapters.in.web.exception;

public record ApiErrorResponse(
    int statusCode,
    String message,
    String error
) {}

