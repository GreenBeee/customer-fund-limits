package com.example.fundloadproducer.model;

import lombok.Value;

import java.time.LocalDateTime;

@Value
public class ErrorResponse {
    String message;
    LocalDateTime timestamp;

    public ErrorResponse(String message) {
        this.message = message;
        this.timestamp = LocalDateTime.now();
    }
}