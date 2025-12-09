package com.innowise.microservice.exception;

public class UserCreationException extends RuntimeException {
    public UserCreationException(String message) {
        super("Error occurred while creating a user: " + message);
    }
}
