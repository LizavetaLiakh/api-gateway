package com.innowise.microservice.exception;

public class RollbackException extends RuntimeException {
    public RollbackException(String message) {
        super("Error occurred during rollback: " + message);
    }
}
