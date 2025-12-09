package com.innowise.microservice.exception;

public class UserDeletingException extends RuntimeException {
    public UserDeletingException(String message) {
        super("Error occurred while deleting a user: " + message);
    }
}
