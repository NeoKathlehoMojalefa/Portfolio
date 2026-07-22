package com.vut.bank.exception;

/**
 * Thrown when a lookup by account number (in the HashMap cache or the
 * database) does not match any existing account.
 */
public class AccountNotFoundException extends Exception {

    public AccountNotFoundException(String message) {
        super(message);
    }
}
