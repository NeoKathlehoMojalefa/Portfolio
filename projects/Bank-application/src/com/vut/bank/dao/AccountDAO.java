package com.vut.bank.dao;

import com.vut.bank.Account;
import com.vut.bank.CurrentAccount;
import com.vut.bank.SavingsAccount;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles all SQL for the "accounts" table, and is the one place in the
 * project that knows how to turn a database row back into the correct
 * Java object - a SavingsAccount or a CurrentAccount - depending on the
 * account_type column. Everywhere else in the app just works with the
 * abstract Account type (POLYMORPHISM again: the caller never needs an
 * if/else on account type, this class handles that once, here).
 */
public class AccountDAO {

    private final TransactionDAO transactionDAO = new TransactionDAO();

    /** Inserts a brand-new account row. Column values depend on the real subclass. */
    public void insertAccount(Account account) throws SQLException {
        String sql = "INSERT INTO accounts "
                   + "(account_number, account_holder, account_type, balance, interest_rate, minimum_balance, overdraft_limit) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, account.getAccountNumber());
            stmt.setString(2, account.getAccountHolder());
            stmt.setDouble(4, account.getBalance());

            if (account instanceof SavingsAccount savings) {
                stmt.setString(3, "SAVINGS");
                stmt.setDouble(5, savings.getInterestRate());
                stmt.setDouble(6, savings.getMinimumBalance());
                stmt.setNull(7, java.sql.Types.DECIMAL);
            } else if (account instanceof CurrentAccount current) {
                stmt.setString(3, "CURRENT");
                stmt.setNull(5, java.sql.Types.DECIMAL);
                stmt.setNull(6, java.sql.Types.DECIMAL);
                stmt.setDouble(7, current.getOverdraftLimit());
            } else {
                throw new IllegalArgumentException("Unknown account subclass: " + account.getClass());
            }

            stmt.executeUpdate();
        }
    }

    /** Persists the current balance of an existing account. Call after every deposit/withdraw. */
    public void updateBalance(String accountNumber, double newBalance) throws SQLException {
        String sql = "UPDATE accounts SET balance = ? WHERE account_number = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setDouble(1, newBalance);
            stmt.setString(2, accountNumber);
            stmt.executeUpdate();
        }
    }

    /** @return true if an account with this number is already in the database. */
    public boolean accountExists(String accountNumber) throws SQLException {
        String sql = "SELECT 1 FROM accounts WHERE account_number = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, accountNumber);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    /** Loads every account row and rebuilds it (with its transaction history) into the correct subclass. */
    public List<Account> getAllAccounts() throws SQLException {
        String sql = "SELECT * FROM accounts ORDER BY created_at ASC";
        List<Account> accounts = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                accounts.add(buildAccountFromRow(rs));
            }
        }
        return accounts;
    }

    /** Reconstructs the correct Account subclass (with history) from one ResultSet row. */
    private Account buildAccountFromRow(ResultSet rs) throws SQLException {
        String accountNumber = rs.getString("account_number");
        String holder = rs.getString("account_holder");
        String type = rs.getString("account_type");
        double balance = rs.getDouble("balance");

        Account account;
        if ("SAVINGS".equals(type)) {
            account = new SavingsAccount(accountNumber, holder, balance,
                    rs.getDouble("interest_rate"), rs.getDouble("minimum_balance"));
        } else if ("CURRENT".equals(type)) {
            account = new CurrentAccount(accountNumber, holder, balance, rs.getDouble("overdraft_limit"));
        } else {
            throw new SQLException("Unrecognised account_type in database: " + type);
        }

        for (var transaction : transactionDAO.getHistoryForAccount(accountNumber)) {
            account.loadTransaction(transaction);
        }
        return account;
    }
}
