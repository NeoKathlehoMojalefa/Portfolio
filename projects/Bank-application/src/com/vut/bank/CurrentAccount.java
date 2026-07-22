package com.vut.bank;

import com.vut.bank.exception.InsufficientFundsException;
import com.vut.bank.exception.InvalidAmountException;

/**
 * A CurrentAccount (South African term for a "checking" account) is
 * allowed to go negative, but only down to -overdraftLimit. This is the
 * other half of the polymorphism demo: same withdraw() method name as
 * SavingsAccount, completely different rule underneath.
 */
public class CurrentAccount extends Account {

    private final double overdraftLimit; // how far below zero the balance may go

    public CurrentAccount(String accountNumber, String accountHolder,
                           double openingBalance, double overdraftLimit) {
        super(accountNumber, accountHolder, openingBalance);
        this.overdraftLimit = overdraftLimit;
    }

    public double getOverdraftLimit() {
        return overdraftLimit;
    }

    @Override
    public String getAccountType() {
        return "Current Account";
    }

    /**
     * Current account rule: balance - amount must not go below
     * -overdraftLimit (e.g. balance R200, overdraft R1000 -> can
     * withdraw up to R1200 before being declined).
     */
    @Override
    public void withdraw(double amount) throws InsufficientFundsException, InvalidAmountException {
        if (amount <= 0) {
            throw new InvalidAmountException("Withdrawal amount must be greater than zero.");
        }
        if (getBalance() - amount < -overdraftLimit) {
            throw new InsufficientFundsException(String.format(
                    "Withdrawal declined: Current account %s has an overdraft limit of R%,.2f "
                  + "(available to withdraw: R%,.2f).",
                    getAccountNumber(), overdraftLimit, getBalance() + overdraftLimit));
        }
        applyBalanceChange(-amount);
        recordTransaction(TransactionType.WITHDRAWAL, amount);
    }
}
