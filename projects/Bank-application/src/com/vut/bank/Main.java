package com.vut.bank;

import com.vut.bank.exception.AccountNotFoundException;
import com.vut.bank.exception.DuplicateAccountException;
import com.vut.bank.exception.InsufficientFundsException;
import com.vut.bank.exception.InvalidAmountException;

import java.sql.SQLException;
import java.util.Scanner;

/**
 * Console entry point. This class is deliberately "thin" - it only
 * handles the menu, user input, and printing results. All real
 * decision-making (validation, balance rules, persistence) lives in
 * Bank/Account/the DAOs, which keeps this class focused on one job.
 *
 * CONTROL STRUCTURES: a while loop keeps the menu on screen until the
 * user chooses to exit, a switch-case dispatches each menu choice, and
 * if-else guards stop obviously bad input (empty names, non-positive
 * amounts) before it is even passed down to the business layer.
 *
 * EXCEPTION HANDLING: every menu action is wrapped in try-catch so a
 * bad amount, an unknown account number, or non-numeric input never
 * crashes the whole program - the user just sees a message and the
 * menu loops again.
 */
public class Main {

    private static final Scanner scanner = new Scanner(System.in);
    private static final Bank bank = new Bank();

    public static void main(String[] args) {
        System.out.println("=====================================");
        System.out.println("      VUT DIPLOMA BANK APPLICATION");
        System.out.println("=====================================");

        try {
            bank.loadAllFromDatabase();
            System.out.println("Connected to MySQL. Loaded " + bank.getAllAccounts().size()
                    + " existing account(s) from the database.");
        } catch (SQLException e) {
            System.out.println("Could not connect to the database: " + e.getMessage());
            System.out.println("Check that MySQL is running and that DBConnection.java has the correct "
                    + "URL / username / password, then restart the application.");
            return; // no point continuing without a database connection
        }

        boolean running = true;
        while (running) {                       // CONTROL STRUCTURE: while loop
            printMenu();
            int choice = readInt("Choose an option: ");

            try {
                switch (choice) {                // CONTROL STRUCTURE: switch-case
                    case 1:
                        openSavingsAccount();
                        break;
                    case 2:
                        openCurrentAccount();
                        break;
                    case 3:
                        deposit();
                        break;
                    case 4:
                        withdraw();
                        break;
                    case 5:
                        checkBalance();
                        break;
                    case 6:
                        viewHistory();
                        break;
                    case 7:
                        transfer();
                        break;
                    case 8:
                        listAllAccounts();
                        break;
                    case 9:
                        applyInterest();
                        break;
                    case 0:
                        running = false;
                        System.out.println("Goodbye!");
                        break;
                    default:
                        System.out.println("Invalid option - please choose a number from the menu above.");
                }
            } catch (AccountNotFoundException | InsufficientFundsException
                     | InvalidAmountException | DuplicateAccountException businessError) {
                // EXCEPTION HANDLING: a business rule was broken - show why, keep running
                System.out.println("Operation failed: " + businessError.getMessage());
            } catch (SQLException dbError) {
                System.out.println("Database error: " + dbError.getMessage());
            }
        }
        scanner.close();
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("-------------------------------------");
        System.out.println("1. Open Savings Account");
        System.out.println("2. Open Current Account");
        System.out.println("3. Deposit");
        System.out.println("4. Withdraw");
        System.out.println("5. Check Balance");
        System.out.println("6. View Transaction History");
        System.out.println("7. Transfer Between Accounts");
        System.out.println("8. List All Accounts");
        System.out.println("9. Apply Monthly Interest (Savings)");
        System.out.println("0. Exit");
        System.out.println("-------------------------------------");
    }

    // ---------------------------------------------------------------
    // Menu actions
    // ---------------------------------------------------------------

    private static void openSavingsAccount() throws DuplicateAccountException, SQLException {
        String number = readNonEmpty("Enter new account number: ");
        String holder = readNonEmpty("Enter account holder's name: ");
        double opening = readDouble("Enter opening deposit (R): ");
        double rate = readDouble("Enter annual interest rate as a decimal (e.g. 0.05 for 5%): ");
        double minBalance = readDouble("Enter minimum balance to maintain (R): ");

        // CONTROL STRUCTURE: if-else guard before we even touch the business layer
        if (opening < minBalance) {
            System.out.println("Opening deposit cannot be less than the minimum balance. Account not created.");
            return;
        }

        SavingsAccount account = bank.openSavingsAccount(number, holder, opening, rate, minBalance);
        System.out.println("Savings account created:\n" + account);
    }

    private static void openCurrentAccount() throws DuplicateAccountException, SQLException {
        String number = readNonEmpty("Enter new account number: ");
        String holder = readNonEmpty("Enter account holder's name: ");
        double opening = readDouble("Enter opening deposit (R): ");
        double overdraft = readDouble("Enter overdraft limit (R): ");

        if (opening < 0) {
            System.out.println("Opening deposit cannot be negative. Account not created.");
            return;
        }

        CurrentAccount account = bank.openCurrentAccount(number, holder, opening, overdraft);
        System.out.println("Current account created:\n" + account);
    }

    private static void deposit() throws AccountNotFoundException, InvalidAmountException, SQLException {
        String number = readNonEmpty("Enter account number: ");
        double amount = readDouble("Enter deposit amount (R): ");

        if (amount <= 0) {                      // if-else guard: reject zero/negative up front
            System.out.println("Deposit amount must be greater than zero.");
            return;
        }
        bank.deposit(number, amount);
        System.out.printf("Deposit successful. New balance: R%,.2f%n", bank.getAccount(number).getBalance());
    }

    private static void withdraw() throws AccountNotFoundException, InsufficientFundsException,
            InvalidAmountException, SQLException {
        String number = readNonEmpty("Enter account number: ");
        double amount = readDouble("Enter withdrawal amount (R): ");

        if (amount <= 0) {                      // if-else guard: prevent negative/zero withdrawals
            System.out.println("Withdrawal amount must be greater than zero.");
            return;
        }
        bank.withdraw(number, amount);
        System.out.printf("Withdrawal successful. New balance: R%,.2f%n", bank.getAccount(number).getBalance());
    }

    private static void checkBalance() throws AccountNotFoundException {
        String number = readNonEmpty("Enter account number: ");
        Account account = bank.getAccount(number);
        System.out.println(account);
    }

    private static void viewHistory() throws AccountNotFoundException {
        String number = readNonEmpty("Enter account number: ");
        Account account = bank.getAccount(number);

        var history = account.getTransactionHistory();
        if (history.isEmpty()) {
            System.out.println("No transactions yet for this account.");
            return;
        }
        System.out.println("Transaction history for " + number + ":");
        for (Transaction t : history) {
            System.out.println("  " + t);
        }
    }

    private static void transfer() throws AccountNotFoundException, InsufficientFundsException,
            InvalidAmountException, SQLException {
        String from = readNonEmpty("Enter source account number: ");
        String to = readNonEmpty("Enter destination account number: ");

        if (from.equals(to)) {
            System.out.println("Source and destination accounts cannot be the same.");
            return;
        }
        double amount = readDouble("Enter amount to transfer (R): ");
        if (amount <= 0) {
            System.out.println("Transfer amount must be greater than zero.");
            return;
        }
        bank.transfer(from, to, amount);
        System.out.println("Transfer of R" + String.format("%,.2f", amount) + " completed successfully.");
    }

    private static void listAllAccounts() {
        var all = bank.getAllAccounts();
        if (all.isEmpty()) {
            System.out.println("No accounts exist yet.");
            return;
        }
        System.out.printf("%-9s | %-20s | %-16s | %s%n", "ACC #", "HOLDER", "TYPE", "BALANCE");
        for (Account account : all) {
            System.out.println(account);
        }
    }

    private static void applyInterest() throws AccountNotFoundException {
        String number = readNonEmpty("Enter savings account number: ");
        Account account = bank.getAccount(number);

        if (account instanceof SavingsAccount savings) {
            savings.applyMonthlyInterest();
            System.out.printf("Interest applied. New balance: R%,.2f%n", savings.getBalance());
        } else {
            System.out.println("Only Savings accounts earn interest.");
        }
    }

    // ---------------------------------------------------------------
    // Input helpers - all user input funnels through here so invalid
    // text can never reach the business logic or crash the program.
    // ---------------------------------------------------------------

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {   // EXCEPTION HANDLING: text instead of a number
                System.out.println("Please enter a whole number.");
            }
        }
    }

    private static double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                return Double.parseDouble(line);
            } catch (NumberFormatException e) {   // EXCEPTION HANDLING: text instead of a number
                System.out.println("Please enter a valid amount, e.g. 250.00");
            }
        }
    }

    private static String readNonEmpty(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            if (!line.isEmpty()) {
                return line;
            }
            System.out.println("This field cannot be empty.");
        }
    }
}
