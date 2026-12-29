package com.snr.exception;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

/** Catches exceptions from any controller and sends a clean JSON message: {"message": "..."} */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<Map<String, String>> badRequest(BadRequestException e) { return reply(HttpStatus.BAD_REQUEST, e.getMessage()); }

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<Map<String, String>> notFound(NotFoundException e) { return reply(HttpStatus.NOT_FOUND, e.getMessage()); }

    @ExceptionHandler(ForbiddenException.class)
    public ResponseEntity<Map<String, String>> forbidden(ForbiddenException e) { return reply(HttpStatus.FORBIDDEN, e.getMessage()); }

    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<Map<String, String>> unauthorized(UnauthorizedException e) { return reply(HttpStatus.UNAUTHORIZED, e.getMessage()); }

    @ExceptionHandler(TooManyRequestsException.class)
    public ResponseEntity<Map<String, String>> tooMany(TooManyRequestsException e) { return reply(HttpStatus.TOO_MANY_REQUESTS, e.getMessage()); }

    // Thrown when a @Valid request DTO breaks a rule such as @NotBlank
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> invalid(MethodArgumentNotValidException e) {
        var error = e.getBindingResult().getFieldErrors().get(0);
        return reply(HttpStatus.BAD_REQUEST, error.getField() + ": " + error.getDefaultMessage());
    }

    // Thrown when the JSON is broken or has a wrong value (for example an unknown role)
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> unreadable(HttpMessageNotReadableException e) {
        return reply(HttpStatus.BAD_REQUEST, "Invalid request data");
    }

    // Database rule broken: double booking race, or deleting something still in use
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, String>> conflict(DataIntegrityViolationException e) {
        return reply(HttpStatus.CONFLICT, "Already booked or still in use");
    }

    private ResponseEntity<Map<String, String>> reply(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(Map.of("message", message));
    }
}
