package com.example.peer_review_platform.models.exceptions;

public class InvalidConfirmationCodeException extends RuntimeException {
    public InvalidConfirmationCodeException(String message) {
        super(message);
    }

    public InvalidConfirmationCodeException(String message, Throwable cause) {
        super(message, cause);
    }
}
