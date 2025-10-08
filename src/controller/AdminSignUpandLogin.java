package controller;

import model.DatabaseConnection;

import java.sql.*;
import java.util.*;

public class AdminSignUpandLogin {


    private static Queue<String> loginAttemptQueue = new LinkedList<>();


    public static boolean login(Scanner scanner) {
        System.out.println("---- Admin Login ----");

        System.out.print("Enter admin username: ");
        String username = scanner.nextLine();
        System.out.print("Enter admin password: ");
        String password = scanner.nextLine();

        loginAttemptQueue.add(username);


        if (validateLogin(username, password)) {
            System.out.println("Admin Login successful!");
            return true;
        } else {
            System.out.println("Invalid admin username or password. Please try again.");
            return false;
        }
    }


    public static boolean validateLogin(String username, String password) {
        String query = "SELECT * FROM admin";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                String dbUsername = rs.getString("username");
                String dbPassword = rs.getString("password");


                if (dbUsername.equals(username) && dbPassword.equals(password)) {
                    System.out.println("Login successful!");
                    return true;
                }
            }

        } catch (SQLException e) {
            System.out.println("Error validating login credentials.");
            e.printStackTrace();
        }

        System.out.println("Invalid username or password.");
        return false;
    }

}
