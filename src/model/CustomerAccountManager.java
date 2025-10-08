package model;

import java.sql.*;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Date;
import java.util.List;
import java.util.LinkedList;

public class CustomerAccountManager {


    public static boolean checkUsernameExists(String accountNumber) {
        String query = "SELECT * FROM customer WHERE account_number = ?";
        try (Connection conn = DatabaseConnection.getConnection();

             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, accountNumber);
            ResultSet rs = stmt.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            System.out.println("Error checking account number existence.");
            e.printStackTrace();
            return false;
        }
    }


    public static void insertCustomerAccount(String accountNumber, String password, String name, Date dob, String address, double initialDeposit) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String query = "INSERT INTO customer (account_number, password, name, dob, address, balance) VALUES (?, ?, ?, ?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, accountNumber);
            stmt.setString(2, password);
            stmt.setString(3, name);
            stmt.setDate(4, dob);
            stmt.setString(5, address);
            stmt.setDouble(6, initialDeposit);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }


    public static void depositMoney(String accountNumber, double amount) {
        try {
            Connection conn = DatabaseConnection.getConnection();


            System.out.println("Inserting transaction:");
            System.out.println("Account: " + accountNumber);
            System.out.println("Type: DEPOSIT");
            System.out.println("Amount: ₹" + amount);
            System.out.println("Date: " + new java.util.Date()); // Prints current date/time

            String updateSql = "UPDATE customer SET balance = balance + ? WHERE account_number = ?";
            PreparedStatement updateStmt = conn.prepareStatement(updateSql);
            updateStmt.setDouble(1, amount);
            updateStmt.setString(2, accountNumber);
            int rows = updateStmt.executeUpdate(); //Excute sql Insert command

            if (rows > 0) {

                String transactionSql = "INSERT INTO transactions (account_number, type, amount, date, date_time) " +
                        "VALUES (?, ?, ?, CURRENT_DATE(), CURRENT_TIME())";
                PreparedStatement transactionStmt = conn.prepareStatement(transactionSql);
                transactionStmt.setString(1, accountNumber);
                transactionStmt.setString(2, "DEPOSIT");
                transactionStmt.setDouble(3, amount);
                transactionStmt.executeUpdate();

                System.out.println("Deposit successful.");
            } else {
                System.out.println("Deposit failed.");
            }
        } catch (Exception e) {
            System.out.println("Error during deposit: " + e.getMessage());
        }
    }


    public static void updateAccountDetails(String accountNumber, String name, Date dob, String address) {
        StringBuilder query = new StringBuilder("UPDATE customer SET ");
        List<Object> params = new LinkedList<>();

        if (!name.trim().isEmpty()) {
            query.append("name = ?, ");
            params.add(name);
        }
        if (dob != null) {
            query.append("dob = ?, ");
            params.add(dob);
        }
        if (!address.trim().isEmpty()) {
            query.append("address = ?, ");
            params.add(address);
        }

        if (params.isEmpty()) {
            System.out.println("No updates provided.");
            return;
        }

        // Remove commas
        query.setLength(query.length() - 2);
        query.append(" WHERE account_number = ?");
        params.add(accountNumber);

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query.toString())) {

            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }

            int rowsUpdated = stmt.executeUpdate();
            if (rowsUpdated > 0) {
                System.out.println("Account updated successfully.");
            } else {
                System.out.println("No matching account found.");
            }

        } catch (SQLException e) {
            System.out.println("Error updating account.");
            e.printStackTrace();
        }
    }


    public static void deleteCustomerAccount(String account_number) {
        String query = "DELETE FROM customer WHERE account_number = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, account_number);
            int rowsAffected = stmt.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("Account deleted successfully!");
            } else {
                System.out.println("Account not found.");
            }
        } catch (SQLException e) {
            System.out.println("Error deleting account.");
            e.printStackTrace();
        }
    }

}
