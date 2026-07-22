package com.vut.bank;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * A single, immutable record of money moving in or out of an account.
 * Every Account keeps an ArrayList<Transaction> as its history (see
 * Account.java) - this class is what fills that list.
 */
public class Transaction {

    private static final DateTimeFormatter DISPLAY_FORMAT =
            DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm:ss");

    private final int id;                 // 0 until the DB assigns a real id
    private final TransactionType type;
    private final double amount;
    private final double balanceAfter;
    private final LocalDateTime timestamp;

    /** Used when creating a brand-new transaction that hasn't been saved yet. */
    public Transaction(TransactionType type, double amount, double balanceAfter) {
        this(0, type, amount, balanceAfter, LocalDateTime.now());
    }

    /** Used when rebuilding a transaction that was loaded back from the database. */
    public Transaction(int id, TransactionType type, double amount,
                        double balanceAfter, LocalDateTime timestamp) {
        this.id = id;
        this.type = type;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.timestamp = timestamp;
    }

    public int getId() {
        return id;
    }

    public TransactionType getType() {
        return type;
    }

    public double getAmount() {
        return amount;
    }

    public double getBalanceAfter() {
        return balanceAfter;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    @Override
    public String toString() {
        return String.format("[%s] %-13s R%,10.2f   (balance after: R%,.2f)",
                timestamp.format(DISPLAY_FORMAT), type, amount, balanceAfter);
    }
}
