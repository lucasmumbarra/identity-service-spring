package com.identityservice.adapters.in.web.exception;

import com.identityservice.application.errors.BadRequestError;
import com.identityservice.application.errors.NotFoundError;
import com.identityservice.application.errors.UnauthorizedError;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApplicationErrorHandler {

  @ExceptionHandler(UnauthorizedError.class)
  public ResponseEntity<ApiErrorResponse> handleUnauthorized(UnauthorizedError ex) {
    return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
        .body(new ApiErrorResponse(HttpStatus.UNAUTHORIZED.value(), ex.getMessage(), ex.getClass().getSimpleName()));
  }

  @ExceptionHandler(BadRequestError.class)
  public ResponseEntity<ApiErrorResponse> handleBadRequest(BadRequestError ex) {
    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
        .body(new ApiErrorResponse(HttpStatus.BAD_REQUEST.value(), ex.getMessage(), ex.getClass().getSimpleName()));
  }

  @ExceptionHandler(NotFoundError.class)
  public ResponseEntity<ApiErrorResponse> handleNotFound(NotFoundError ex) {
    return ResponseEntity.status(HttpStatus.NOT_FOUND)
        .body(new ApiErrorResponse(HttpStatus.NOT_FOUND.value(), ex.getMessage(), ex.getClass().getSimpleName()));
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ApiErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
    // Keep shape close to Nest filter; message is intentionally compact.
    String message = "Validation failed";
    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
        .body(new ApiErrorResponse(HttpStatus.BAD_REQUEST.value(), message, "BadRequestError"));
  }
}

