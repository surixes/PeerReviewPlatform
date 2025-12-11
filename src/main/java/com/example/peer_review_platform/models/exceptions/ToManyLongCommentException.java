package com.example.peer_review_platform.models.exceptions;

public class ToManyLongCommentException extends RuntimeException {
    public ToManyLongCommentException(String message) {
        super(message);
    }

    public ToManyLongCommentException(String message, Throwable cause) {
        super(message, cause);
    }
}
