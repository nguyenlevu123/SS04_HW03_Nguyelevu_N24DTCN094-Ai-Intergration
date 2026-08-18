package com.example.etl.exception;

public class InvalidIncidentDataException extends RuntimeException {
    public InvalidIncidentDataException(String message) {
        super(message);
    }

    public InvalidIncidentDataException(String message, Throwable cause) {
        super(message, cause);
    }
}
