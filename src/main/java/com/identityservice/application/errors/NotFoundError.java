package com.identityservice.application.errors;

public class NotFoundError extends RuntimeException {
  public NotFoundError(String message) {
    super(message);
  }
}

