package com.vut.bank.exception;

/**
 * Thrown when a withdrawal (or transfer) would break an account's rules -
 * e.g. taking a SavingsAccount below its minimum balance, or a
 * CurrentAccount beyond its overdraft limit.
 *
 * This is a CHECKED exception (extends Exception, not RuntimeException)
 * on purpose: callers are forced to handle it with try-catch, which is
 * exactly the "don't let the program crash on bad input" behaviour the
 * assignment asks for.
 */
public class InsufficientFundsException extends Exception {

    public InsufficientFundsException(String message) {
        super(message);
    }
}
