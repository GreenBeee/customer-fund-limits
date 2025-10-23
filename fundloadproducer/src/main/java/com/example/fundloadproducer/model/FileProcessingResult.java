package com.example.fundloadproducer.model;

public record FileProcessingResult(int totalLines, int successCount, int failureCount) {

    public double getSuccessRate() {
        return totalLines > 0 ? (double) successCount / totalLines * 100 : 0;
    }
}