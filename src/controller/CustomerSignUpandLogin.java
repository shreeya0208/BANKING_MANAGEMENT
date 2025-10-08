package controller;

import model.DatabaseConnection;

import java.sql.*;
import java.util.Scanner;

public class CustomerSignUpandLogin {

    // Sign-up method
    public static void signUp(Scanner scanner) {
        System.out.println("Enter your details to sign up.");

        System.out.print("Enter full name: ");
        String fullName = scanner.nextLine().trim();

        System.out.print("Enter a password: ");
        String password = scanner.nextLine().trim();

        System.out.print("Enter your Date of Birth (YYYY-MM-DD): ");
        String dob = scanner.nextLine().trim();

        System.out.print("Enter your address: ");
        String address = scanner.nextLine().trim();


        System.out.print("Enter initial deposit amount: ₹");
        double initialDeposit = scanner.nextDouble();
        scanner.nextLine();


        String accountNumber = generateUniqueAccountNumber();
        AdminActions.accountTree.insert(accountNumber);

        try (Connection conn = DatabaseConnection.getConnection()) {
            String insertQuery = "INSERT INTO customer (account_number, password, name, dob, address, balance) VALUES (?, ?, ?, ?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(insertQuery);

            stmt.setString(1, accountNumber);
            stmt.setString(2, password);
            stmt.setString(3, fullName);
            stmt.setString(4, dob);
            stmt.setString(5, address);
            stmt.setDouble(6, initialDeposit);

            stmt.executeUpdate();

            System.out.println("Account created successfully!");
            System.out.println("Your account number is: " + accountNumber);
        } catch (SQLException e) {
            System.out.println("Error during sign up: " + e.getMessage());
        }
    }


    private static String generateUniqueAccountNumber() {
        String accountNumber = null;
        boolean isUnique = false;

        while (!isUnique) {

            long randomNumber = (long) (Math.random() * 90_000_000_000L) + 1_000_000_000L;
            accountNumber = String.valueOf(randomNumber);

 //Sql Query to check how many customer have the same accountNumber !!
            try (Connection conn = DatabaseConnection.getConnection()) {
                String sql = "SELECT COUNT(*) FROM customer WHERE account_number = ?";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setString(1, accountNumber);
                ResultSet rs = stmt.executeQuery();

                if (rs.next() && rs.getInt(1) == 0) {
                    // If count is 0, account number is unique
                    isUnique = true;
                }
            } catch (SQLException e) {
                System.out.println("Error checking account number uniqueness: " + e.getMessage());
            }
        }

        return accountNumber;
    }



    public static String login(Scanner scanner) {
        try {
            Connection conn = DatabaseConnection.getConnection();

            System.out.print("Enter account number: ");
            String accountNumber = scanner.nextLine().trim();

            System.out.print("Enter password: ");
            String password = scanner.nextLine().trim();



            String sql = "SELECT * FROM customer WHERE account_number = ? AND password = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, accountNumber);
            stmt.setString(2, password);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return accountNumber;
            } else {
                System.out.println("Invalid account number or password.");
                return null;
            }
        } catch (Exception e) {
            System.out.println("Login error: " + e.getMessage());
            return null;
        }
    }



}
