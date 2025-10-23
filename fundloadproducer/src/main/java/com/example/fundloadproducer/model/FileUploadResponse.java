package com.example.fundloadproducer.model;

public record FileUploadResponse(boolean success, String message, FileProcessingResult details) {
}
