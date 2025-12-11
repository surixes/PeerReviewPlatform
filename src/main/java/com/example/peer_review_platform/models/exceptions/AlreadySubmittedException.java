package com.example.peer_review_platform.models.exceptions;

public class AlreadySubmittedException extends RuntimeException {

    public AlreadySubmittedException(String message) {
        super(message);
    }

    public AlreadySubmittedException(String message, Throwable cause) {
        super(message, cause);
    }
}
