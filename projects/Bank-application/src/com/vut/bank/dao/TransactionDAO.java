package com.vut.bank.dao;

import com.vut.bank.Transaction;
import com.vut.bank.TransactionType;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles all SQL for the "transactions" table. Kept separate from
 * AccountDAO so each class has one job (accounts vs. their history).
 */
public class TransactionDAO {

    /** Inserts one transaction row for the given account. */
    public void insertTransaction(String accountNumber, Transaction transaction) throws SQLException {
        String sql = "INSERT INTO transactions (account_number, type, amount, balance_after, transaction_date) "
                   + "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, accountNumber);
            stmt.setString(2, transaction.getType().name());
            stmt.setDouble(3, transaction.getAmount());
            stmt.setDouble(4, transaction.getBalanceAfter());
            stmt.setTimestamp(5, Timestamp.valueOf(transaction.getTimestamp()));
            stmt.executeUpdate();
        }
    }

    /** Returns the full transaction history for one account, oldest first. */
    public List<Transaction> getHistoryForAccount(String accountNumber) throws SQLException {
        String sql = "SELECT transaction_id, type, amount, balance_after, transaction_date "
                   + "FROM transactions WHERE account_number = ? ORDER BY transaction_date ASC, transaction_id ASC";

        List<Transaction> history = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, accountNumber);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Transaction t = new Transaction(
                            rs.getInt("transaction_id"),
                            TransactionType.valueOf(rs.getString("type")),
                            rs.getDouble("amount"),
                            rs.getDouble("balance_after"),
                            rs.getTimestamp("transaction_date").toLocalDateTime()
                    );
                    history.add(t);
                }
            }
        }
        return history;
    }
}
