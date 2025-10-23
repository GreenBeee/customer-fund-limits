package com.example.fundloadprocessor.exception;

import lombok.Getter;

@Getter
public class InvalidAmountFormatException extends FundLoadException {
    private final String rawAmount;

    public InvalidAmountFormatException(String rawAmount, Throwable cause) {
        super("Invalid amount format: " + rawAmount, cause);
        this.rawAmount = rawAmount;
    }

}