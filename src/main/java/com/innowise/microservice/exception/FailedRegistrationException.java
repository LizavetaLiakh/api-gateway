package com.innowise.microservice.exception;

public class FailedRegistrationException extends RuntimeException {
    public FailedRegistrationException(String message) {
        super("Registration failed: " + message);
    }
}
