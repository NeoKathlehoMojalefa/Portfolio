package com.vut.bank;

import com.vut.bank.exception.InsufficientFundsException;
import com.vut.bank.exception.InvalidAmountException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Account is the blueprint every account "object" is stamped from
 * (CLASSES & OBJECTS). It is declared abstract because a plain "Account"
 * with no withdrawal rules should never exist on its own - only its
 * subclasses SavingsAccount and CurrentAccount can be instantiated
 * (INHERITANCE).
 *
 * ENCAPSULATION: every field is private. Nothing outside this class can
 * reach in and set accountNumber or balance directly - the only way to
 * change balance is to go through deposit()/withdraw(), which validate
 * the change first. That is the whole point of encapsulation: it is not
 * about hiding data for its own sake, it is about making sure the data
 * can never end up in an invalid state (like a negative balance nobody
 * approved of).
 */
public abstract class Account {

    private final String accountNumber;
    private final String accountHolder;
    private double balance;
    private final List<Transaction> transactionHistory;

    protected Account(String accountNumber, String accountHolder, double openingBalance) {
        this.accountNumber = accountNumber;
        this.accountHolder = accountHolder;
        this.balance = openingBalance;
        this.transactionHistory = new ArrayList<>();  // DATA COLLECTIONS: per-account history
    }

    // ---------------------------------------------------------------
    // Getters only - no public setBalance()/setAccountNumber(). That is
    // deliberate: callers cannot bypass deposit()/withdraw() validation.
    // ---------------------------------------------------------------

    public String getAccountNumber() {
        return accountNumber;
    }

    public String getAccountHolder() {
        return accountHolder;
    }

    public double getBalance() {
        return balance;
    }

    /** Read-only view - callers get a copy of the reference list, not the live list. */
    public List<Transaction> getTransactionHistory() {
        return Collections.unmodifiableList(transactionHistory);
    }

    // ---------------------------------------------------------------
    // POLYMORPHISM: getAccountType() and withdraw() are declared here
    // but each subclass provides its own implementation. Code that only
    // knows it is holding an "Account" (e.g. Bank.java) can call
    // account.withdraw(amount) and the CORRECT version - Savings rules
    // or Current rules - runs automatically depending on the real
    // object underneath. That is polymorphism: one method call, many
    // possible behaviours, chosen at runtime.
    // ---------------------------------------------------------------

    /** @return a short label such as "Savings Account" or "Current Account". */
    public abstract String getAccountType();

    /**
     * Attempts to withdraw {@code amount}. Each subclass enforces its own
     * rule (minimum balance for Savings, overdraft limit for Current).
     */
    public abstract void withdraw(double amount)
            throws InsufficientFundsException, InvalidAmountException;

    /**
     * Deposits are the same for every account type, so this is implemented
     * once here rather than repeated in every subclass.
     */
    public void deposit(double amount) throws InvalidAmountException {
        if (amount <= 0) {
            throw new InvalidAmountException("Deposit amount must be greater than zero.");
        }
        balance += amount;
        recordTransaction(TransactionType.DEPOSIT, amount);
    }

    /**
     * Shared helper subclasses use once they have validated a withdrawal
     * is allowed. Kept protected so outside code still cannot move money
     * without going through withdraw()/deposit().
     */
    protected void applyBalanceChange(double delta) {
        this.balance += delta;
    }

    protected void recordTransaction(TransactionType type, double amount) {
        transactionHistory.add(new Transaction(type, amount, this.balance));
    }

    /**
     * Used by AccountDAO when re-loading transaction rows from the
     * database, so the in-memory history matches what is persisted.
     */
    public void loadTransaction(Transaction transaction) {
        transactionHistory.add(transaction);
    }

    @Override
    public String toString() {
        return String.format("%-9s | %-20s | %-16s | R%,.2f",
                accountNumber, accountHolder, getAccountType(), balance);
    }
}
