package com.example.newsaggregator.server.exception;

public class NewsNotFoundException extends RuntimeException {
    public NewsNotFoundException(String message) { super(message); }
}
