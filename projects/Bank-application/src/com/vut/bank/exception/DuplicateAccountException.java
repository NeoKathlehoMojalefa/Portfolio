package com.vut.bank.exception;

/**
 * Thrown when trying to create an account using a number that already
 * exists, either in memory or in the database.
 */
public class DuplicateAccountException extends Exception {

    public DuplicateAccountException(String message) {
        super(message);
    }
}
