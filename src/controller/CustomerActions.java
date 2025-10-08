package controller;


import model.DatabaseConnection;

import java.sql.*;
import java.util.Scanner;
import java.util.LinkedList;
import java.util.Queue;
import java.sql.Date;
import java.sql.Time;
import java.util.Calendar;

public class CustomerActions {


    public static LinkedList<Transaction> transactionHistory = new LinkedList<>();


    public static Queue<TransactionRequest> transactionQueue = new LinkedList<>();



    public static void depositMoney(Scanner scanner) {
        System.out.print("Enter account number to deposit into: ");
        String accountNumber = scanner.nextLine().trim();
        if (!AdminActions.accountTree.search(accountNumber)) {
            System.out.println("Account does not exist in the system.");
            return;
        }

        if (accountNumber.isEmpty()) {
            System.out.println("Error: Account number cannot be empty!");
            return;
        }

        System.out.print("Enter amount to deposit: ");
        double amount = scanner.nextDouble();
        scanner.nextLine();

        if (amount <= 0) {
            System.out.println("Amount must be greater than zero.");
            return;
        }

        try {
            Connection conn = DatabaseConnection.getConnection();
                   // for fetching balance !!
            String checkSql = "SELECT balance FROM customer WHERE account_number = ?";
            PreparedStatement checkStmt = conn.prepareStatement(checkSql);
            checkStmt.setString(1, accountNumber);
            ResultSet rs = checkStmt.executeQuery();

            if (rs.next()) {
                double currentBalance = rs.getDouble("balance");
                double newBalance = currentBalance + amount;

                String updateSql = "UPDATE customer SET balance = ? WHERE account_number = ?";
                PreparedStatement updateStmt = conn.prepareStatement(updateSql);
                updateStmt.setDouble(1, newBalance);
                updateStmt.setString(2, accountNumber);
                updateStmt.executeUpdate();


                Calendar calendar = Calendar.getInstance();
                Date currentDate = new Date(calendar.getTimeInMillis());
                Time currentTime = new Time(calendar.getTimeInMillis());


                String insertTxn = "INSERT INTO transactions (account_number, type, amount, date, date_time) VALUES (?, ?, ?, ?, ?)";
                PreparedStatement txnStmt = conn.prepareStatement(insertTxn);
                txnStmt.setString(1, accountNumber);
                txnStmt.setString(2, "DEPOSIT");
                txnStmt.setDouble(3, amount);
                txnStmt.setDate(4, currentDate);
                txnStmt.setTime(5, currentTime);
                txnStmt.executeUpdate();


                transactionHistory.add(new Transaction(accountNumber, "DEPOSIT", amount, currentDate, currentTime));

                System.out.println("Deposit successful!");
            } else {
                System.out.println("Error: Account not found.");
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }


    public static void withdrawMoney(Scanner scanner, String loggedInAccount) {
        if (loggedInAccount == null || loggedInAccount.isEmpty()) {
            System.out.println("Error: You are not logged in.");
            return;
        }

        System.out.print("Enter amount to withdraw: ");
        double amount = scanner.nextDouble();
        scanner.nextLine();

        if (amount <= 0) {
            System.out.println("Amount must be greater than zero.");
            return;
        }

        try {
            Connection conn = DatabaseConnection.getConnection();

            String checkSql = "SELECT balance FROM customer WHERE account_number = ?";
            PreparedStatement checkStmt = conn.prepareStatement(checkSql);
            checkStmt.setString(1, loggedInAccount);
            ResultSet rs = checkStmt.executeQuery();

            if (rs.next()) {
                double currentBalance = rs.getDouble("balance");

                if (amount > currentBalance) {
                    System.out.println("Insufficient balance.");
                    return;
                }

                double newBalance = currentBalance - amount;
                String updateSql = "UPDATE customer SET balance = ? WHERE account_number = ?";
                PreparedStatement updateStmt = conn.prepareStatement(updateSql);
                updateStmt.setDouble(1, newBalance);
                updateStmt.setString(2, loggedInAccount);
                updateStmt.executeUpdate();


                Calendar calendar = Calendar.getInstance();
                Date currentDate = new Date(calendar.getTimeInMillis());
                Time currentTime = new Time(calendar.getTimeInMillis());


                String insertTxn = "INSERT INTO transactions (account_number, type, amount, date, date_time) VALUES (?, ?, ?, ?, ?)";
                PreparedStatement txnStmt = conn.prepareStatement(insertTxn);
                txnStmt.setString(1, loggedInAccount);
                txnStmt.setString(2, "WITHDRAW");
                txnStmt.setDouble(3, amount);
                txnStmt.setDate(4, currentDate);
                txnStmt.setTime(5, currentTime);
                txnStmt.executeUpdate();

                transactionHistory.add(new Transaction(loggedInAccount, "WITHDRAW", amount, currentDate, currentTime));

                System.out.println("Withdrawal successful!");
            } else {
                System.out.println("Error: Account not found.");
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
    // View transaction history
    public static void viewTransactionHistory(String accountNumber) {

        boolean foundTransactions = false;

        System.out.println("\n Transaction History:");


        for (Transaction txn : transactionHistory) {
            if (txn.accountNumber.equals(accountNumber)) {
                // Print the transaction details for the account
                System.out.println("Account: " + txn.accountNumber + " | Type: " + txn.type +
                        " | Amount: ₹" + txn.amount + " | Date: " + txn.date + " | Time: " + txn.time);
                foundTransactions = true;
            }
        }


        if (!foundTransactions) {
            System.out.println("No transaction history found for this account.");
        }
    }



    public static void checkBalance(String loggedInAccount) {
        if (loggedInAccount == null || loggedInAccount.isEmpty()) {
            System.out.println("Error: You are not logged in.");
            return;
        }

        try {
            Connection conn = DatabaseConnection.getConnection();
            String sql = "SELECT balance FROM customer WHERE account_number = ?"; //Prepares sql query to get balance of the account
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, loggedInAccount);
            ResultSet rs = stmt.executeQuery();

            // If record found
            if (rs.next()) {
                System.out.println("Your current balance: ₹" + rs.getDouble("balance"));
            } else {
                System.out.println("Error: Account not found.");
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
    public static void viewPendingTransactions(String loggedInCustomerAccountNumber) {
        if (transactionQueue.isEmpty()) {
            System.out.println("No pending transactions.");
        } else {
            System.out.println("Pending Transactions:");
            for (TransactionRequest request : transactionQueue) {
                System.out.println(request.toString());
            }
        }
    }



    // Transaction class to represent each transaction
    static class Transaction {
        String accountNumber;
        String type;
        double amount;
        Date date;
        Time time;

        // Constructor updated to accept java.sql.Date and java.sql.Time
        public Transaction(String accountNumber, String type, double amount, Date date, Time time) {
            this.accountNumber = accountNumber;
            this.type = type;
            this.amount = amount;
            this.date = date;
            this.time = time;
        }
        public Transaction(String accountNumber,double amount){
            this.accountNumber = accountNumber;
            this.amount = amount;
        }

        @Override
        public String toString() {
            return "Account: " + accountNumber + " | Type: " + type + " | Amount: ₹" + amount +
                    " | Date: " + date + " | Time: " + time;
        }
    }


    // TransactionRequest class for pending transactions in Queue
    static class TransactionRequest {
        String accountNumber;
        String type;
        double amount;

        public TransactionRequest(String accountNumber, String type, double amount) {
            this.accountNumber = accountNumber;
            this.type = type;
            this.amount = amount;
        }

        @Override
        public String toString() {
            return "Account: " + accountNumber + " | Type: " + type + " | Amount: ₹" + amount;
        }
    }
}
