package com.example.fundloadprocessor.exception;

public class FundLoadException extends RuntimeException {
    public FundLoadException(String message) {
        super(message);
    }

    public FundLoadException(String message, Throwable cause) {
        super(message, cause);
    }
}