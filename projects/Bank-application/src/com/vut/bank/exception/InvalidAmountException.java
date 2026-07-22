package com.vut.bank.exception;

/**
 * Thrown when a deposit/withdrawal amount is zero, negative, or otherwise
 * not a sensible monetary value.
 */
public class InvalidAmountException extends Exception {

    public InvalidAmountException(String message) {
        super(message);
    }
}
