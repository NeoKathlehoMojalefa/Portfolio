package com.vut.bank.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * DATABASE CONNECTIVITY (JDBC): a single place that knows how to open a
 * connection to MySQL. Every DAO asks this class for a Connection
 * instead of hard-coding the URL/user/password itself.
 *
 * Change the three constants below to match your own MySQL setup
 * (see the README that ships with this project).
 */
public final class DBConnection {

    private static final String URL =
            "jdbc:mysql://localhost:3306/bankdb?useSSL=false&serverTimezone=UTC";
    private static final String USER = "bankuser";
    private static final String PASSWORD = "BankPass123!";

    private DBConnection() {
        // utility class - never instantiated
    }

    /**
     * Opens a brand new connection. Callers are expected to close it
     * themselves, ideally with try-with-resources - see AccountDAO for
     * the pattern used throughout this project.
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
