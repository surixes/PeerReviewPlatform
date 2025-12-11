package com.example.peer_review_platform.models.exceptions;

public class InsufficientCoinsException extends RuntimeException {
    public InsufficientCoinsException(String message) {
        super(message);
    }

    public InsufficientCoinsException(String message, Throwable cause) {
        super(message, cause);
    }
}
