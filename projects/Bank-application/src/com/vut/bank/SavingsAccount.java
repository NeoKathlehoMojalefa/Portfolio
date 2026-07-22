package com.vut.bank;

import com.vut.bank.exception.InsufficientFundsException;
import com.vut.bank.exception.InvalidAmountException;

/**
 * A SavingsAccount cannot be withdrawn from if doing so would drop the
 * balance below its minimumBalance, and it earns interest over time.
 * This is the INHERITANCE + POLYMORPHISM half of the assignment: it
 * extends Account and overrides withdraw()/getAccountType() with its
 * own rules instead of copy-pasting Account's code.
 */
public class SavingsAccount extends Account {

    private final double interestRate;      // e.g. 0.05 = 5% per year
    private final double minimumBalance;    // balance may never fall below this

    public SavingsAccount(String accountNumber, String accountHolder,
                           double openingBalance, double interestRate, double minimumBalance) {
        super(accountNumber, accountHolder, openingBalance);
        this.interestRate = interestRate;
        this.minimumBalance = minimumBalance;
    }

    public double getInterestRate() {
        return interestRate;
    }

    public double getMinimumBalance() {
        return minimumBalance;
    }

    @Override
    public String getAccountType() {
        return "Savings Account";
    }

    /**
     * Savings rule: balance - amount must not go below minimumBalance.
     */
    @Override
    public void withdraw(double amount) throws InsufficientFundsException, InvalidAmountException {
        if (amount <= 0) {
            throw new InvalidAmountException("Withdrawal amount must be greater than zero.");
        }
        if (getBalance() - amount < minimumBalance) {
            throw new InsufficientFundsException(String.format(
                    "Withdrawal declined: Savings account %s must keep a minimum balance of R%,.2f "
                  + "(available to withdraw: R%,.2f).",
                    getAccountNumber(), minimumBalance, getBalance() - minimumBalance));
        }
        applyBalanceChange(-amount);
        recordTransaction(TransactionType.WITHDRAWAL, amount);
    }

    /** Adds one interest payment to the balance and logs it as a transaction. */
    public void applyMonthlyInterest() {
        double interest = getBalance() * (interestRate / 12.0);
        if (interest > 0) {
            applyBalanceChange(interest);
            recordTransaction(TransactionType.INTEREST, interest);
        }
    }
}
