package com.vut.bank;

/**
 * The kinds of movements that can happen on an account. Using an enum
 * instead of a raw String stops typos like "withdrawl" from ever being
 * stored, and lets switch-statements be exhaustive.
 */
public enum TransactionType {
    DEPOSIT,
    WITHDRAWAL,
    TRANSFER_IN,
    TRANSFER_OUT,
    INTEREST
}
