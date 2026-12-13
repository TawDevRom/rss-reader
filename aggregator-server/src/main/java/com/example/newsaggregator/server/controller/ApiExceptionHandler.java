package com.example.newsaggregator.server.controller;

import com.example.newsaggregator.core.exception.FeedParsingException;
import com.example.newsaggregator.core.exception.NewsValidationException;
import com.example.newsaggregator.server.exception.NewsNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.time.Instant;
import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(NewsNotFoundException.class)
    public ResponseEntity<Map<String, Object>> notFound(RuntimeException exception) {
        return response(HttpStatus.NOT_FOUND, exception.getMessage());
    }
    @ExceptionHandler({NewsValidationException.class, IllegalArgumentException.class})
    public ResponseEntity<Map<String, Object>> badRequest(RuntimeException exception) {
        return response(HttpStatus.BAD_REQUEST, exception.getMessage());
    }
    @ExceptionHandler(FeedParsingException.class)
    public ResponseEntity<Map<String, Object>> feedError(FeedParsingException exception) {
        return response(HttpStatus.BAD_GATEWAY, exception.getMessage());
    }
    private ResponseEntity<Map<String, Object>> response(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(Map.of(
                "timestamp", Instant.now().toString(),
                "status", status.value(),
                "error", status.getReasonPhrase(),
                "message", message == null ? "Ошибка" : message));
    }
}
