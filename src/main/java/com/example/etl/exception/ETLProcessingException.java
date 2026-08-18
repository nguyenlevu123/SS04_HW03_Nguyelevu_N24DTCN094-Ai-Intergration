package com.example.etl.exception;

public class ETLProcessingException extends RuntimeException {
    public ETLProcessingException(String message) {
        super(message);
    }

    public ETLProcessingException(String message, Throwable cause) {
        super(message, cause);
    }
}
