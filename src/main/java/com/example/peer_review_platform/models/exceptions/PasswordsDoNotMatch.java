package com.example.peer_review_platform.models.exceptions;

public class PasswordsDoNotMatch extends RuntimeException {
    
    public PasswordsDoNotMatch(String message) {
        super(message);
    }

    public PasswordsDoNotMatch(String message, Throwable cause) {
        super(message, cause);
    }
}
