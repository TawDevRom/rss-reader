package com.example.newsaggregator.core.exception;

public class FeedParsingException extends RuntimeException {
    public FeedParsingException(String message) { super(message); }
    public FeedParsingException(String message, Throwable cause) { super(message, cause); }
}
