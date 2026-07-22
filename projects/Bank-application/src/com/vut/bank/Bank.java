package com.vut.bank;

import com.vut.bank.dao.AccountDAO;
import com.vut.bank.dao.TransactionDAO;
import com.vut.bank.exception.AccountNotFoundException;
import com.vut.bank.exception.DuplicateAccountException;
import com.vut.bank.exception.InsufficientFundsException;
import com.vut.bank.exception.InvalidAmountException;

import java.sql.SQLException;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Bank is the "front desk": every operation Main.java offers (create
 * account, deposit, withdraw, transfer, look up an account...) goes
 * through here.
 *
 * DATA COLLECTIONS: accounts are kept in a HashMap<String, Account> so
 * looking one up by account number is O(1) instead of scanning a list.
 *
 * JDBC: the HashMap is only a fast in-memory cache. Every change that
 * matters (new account, new balance) is also written through to MySQL
 * via AccountDAO/TransactionDAO, and on startup loadAllFromDatabase()
 * rebuilds the HashMap from what is in the database - so data survives
 * the program being closed and reopened, as required.
 */
public class Bank {

    private final Map<String, Account> accounts = new HashMap<>();
    private final AccountDAO accountDAO = new AccountDAO();
    private final TransactionDAO transactionDAO = new TransactionDAO();

    /** Call once at startup to populate the in-memory cache from MySQL. */
    public void loadAllFromDatabase() throws SQLException {
        accounts.clear();
        for (Account account : accountDAO.getAllAccounts()) {
            accounts.put(account.getAccountNumber(), account);
        }
    }

    public SavingsAccount openSavingsAccount(String accountNumber, String holder,
                                              double openingBalance, double interestRate,
                                              double minimumBalance)
            throws DuplicateAccountException, SQLException {

        ensureNotDuplicate(accountNumber);
        SavingsAccount account = new SavingsAccount(accountNumber, holder, openingBalance, interestRate, minimumBalance);
        accountDAO.insertAccount(account);
        accounts.put(accountNumber, account);
        return account;
    }

    public CurrentAccount openCurrentAccount(String accountNumber, String holder,
                                              double openingBalance, double overdraftLimit)
            throws DuplicateAccountException, SQLException {

        ensureNotDuplicate(accountNumber);
        CurrentAccount account = new CurrentAccount(accountNumber, holder, openingBalance, overdraftLimit);
        accountDAO.insertAccount(account);
        accounts.put(accountNumber, account);
        return account;
    }

    public Account getAccount(String accountNumber) throws AccountNotFoundException {
        Account account = accounts.get(accountNumber);
        if (account == null) {
            throw new AccountNotFoundException("No account found with number: " + accountNumber);
        }
        return account;
    }

    public void deposit(String accountNumber, double amount)
            throws AccountNotFoundException, InvalidAmountException, SQLException {

        Account account = getAccount(accountNumber);
        account.deposit(amount);                                   // in-memory + validation
        accountDAO.updateBalance(accountNumber, account.getBalance()); // persist new balance
        persistLastTransaction(account);                            // persist the ledger entry
    }

    /**
     * Withdraws from an account. Because Account.withdraw() is
     * abstract, calling account.withdraw(amount) here automatically
     * runs SavingsAccount's rule or CurrentAccount's rule - Bank never
     * needs to know or care which one it is holding. That indirection
     * IS the polymorphism principle in action.
     */
    public void withdraw(String accountNumber, double amount)
            throws AccountNotFoundException, InsufficientFundsException, InvalidAmountException, SQLException {

        Account account = getAccount(accountNumber);
        account.withdraw(amount);
        accountDAO.updateBalance(accountNumber, account.getBalance());
        persistLastTransaction(account);
    }

    public void transfer(String fromAccountNumber, String toAccountNumber, double amount)
            throws AccountNotFoundException, InsufficientFundsException, InvalidAmountException, SQLException {

        Account from = getAccount(fromAccountNumber);
        Account to = getAccount(toAccountNumber);

        from.withdraw(amount);
        accountDAO.updateBalance(from.getAccountNumber(), from.getBalance());
        persistLastTransaction(from);

        to.deposit(amount);
        accountDAO.updateBalance(to.getAccountNumber(), to.getBalance());
        persistLastTransaction(to);
    }

    public Collection<Account> getAllAccounts() {
        return accounts.values();
    }

    private void ensureNotDuplicate(String accountNumber) throws DuplicateAccountException, SQLException {
        if (accounts.containsKey(accountNumber) || accountDAO.accountExists(accountNumber)) {
            throw new DuplicateAccountException("An account already exists with number: " + accountNumber);
        }
    }

    /** Writes the most recent in-memory transaction for this account to the database. */
    private void persistLastTransaction(Account account) throws SQLException {
        List<Transaction> history = account.getTransactionHistory();
        Transaction latest = history.get(history.size() - 1);
        transactionDAO.insertTransaction(account.getAccountNumber(), latest);
    }
}
