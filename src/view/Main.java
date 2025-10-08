package view;

import controller.AdminActions;
import controller.AdminSignUpandLogin;
import controller.CustomerActions;
import controller.CustomerSignUpandLogin;
import model.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        rebuildAccountTree();
          if (DatabaseConnection.getConnection() == null) {
            System.out.println("Database Connection Failed!");
            return;
        }


        boolean loggedIn = false;
        while (!loggedIn) {
            System.out.println("Welcome to the Banking System");
            System.out.println("1. Admin Login");
            System.out.println("2. Customer Login");
            System.out.println("3. Customer Sign Up");
            System.out.println("4. Exit");
            System.out.print("Enter your choice: ");
            int choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1:
                    if (AdminSignUpandLogin.login(scanner)) {
                        loggedIn = true;
                        showAdminDashboard(scanner);
                    }
                    break;
                case 2:
                    String accountNumber = CustomerSignUpandLogin.login(scanner);
                    if (accountNumber != null) {
                        System.out.println("Customer logged in successfully!");
                        loggedIn = true;
                        showCustomerDashboard(scanner, accountNumber);
                    }
                    break;
                case 3:
                    CustomerSignUpandLogin.signUp(scanner);
                    break;
                case 4:
                    System.out.println("Exiting the system...");
                    System.exit(0);
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }
    public static void rebuildAccountTree() {
        String query = "SELECT account_number FROM customer";  // Query to get all account numbers

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

            // Rebuild the tree by inserting each account number into the BST
            while (rs.next()) {
                String accountNumber = rs.getString("account_number");
                AdminActions.accountTree.insert(accountNumber);  // Insert account number into BST
            }


        } catch (SQLException e) {
            System.out.println("Error rebuilding account tree: " + e.getMessage());
        }
    }


    private static void showAdminDashboard(Scanner scanner) {
        System.out.println("\n===============================");
        System.out.println(" Welcome to the Admin Dashboard ");
        System.out.println("===============================");

        while (true) {
            System.out.println("1. Create Customer Account");
            System.out.println("2. View Customer Accounts");
            System.out.println("3. Deposit Money to Customer Account");
            System.out.println("4. Withdraw Money from Customer Account");
            System.out.println("5. Update Customer Account");
            System.out.println("6. Delete Customer Account");
            System.out.println("7. Logout");
            System.out.print("Enter your choice: ");
            int choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1:
                    AdminActions.createCustomerAccount(scanner);
                    break;
                case 2:
                    AdminActions.viewCustomerAccounts(scanner);
                    break;
                case 3:
                    AdminActions.depositMoney(scanner);
                    break;
                case 4:
                    AdminActions.withdrawMoney(scanner);
                    break;
                case 5:
                    AdminActions.updateCustomerAccount(scanner);
                    break;
                case 6:
                    AdminActions.deleteCustomerAccount(scanner);
                    break;
                case 7:
                    System.out.println("Logging out...");
                    return;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }



    private static void showCustomerDashboard(Scanner scanner, String loggedInCustomerAccountNumber) {
        System.out.println("\n===============================");
        System.out.println(" Welcome to the Customer Dashboard ");
        System.out.println("===============================");

        while (true) {
            System.out.println("1. Deposit Money");
            System.out.println("2. Withdraw Money");
            System.out.println("3. View Transaction History");
            System.out.println("4. Check Balance");
            System.out.println("5. View Pending Transactions");
            System.out.println("6. Logout");
            System.out.print("Enter your choice: ");
            int choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1:
                    CustomerActions.depositMoney(scanner);
                    break;
                case 2:
                    CustomerActions.withdrawMoney(scanner, loggedInCustomerAccountNumber);
                    break;
                case 3:
                    CustomerActions.viewTransactionHistory(loggedInCustomerAccountNumber);
                    break;
                case 4:
                    CustomerActions.checkBalance(loggedInCustomerAccountNumber);
                    break;
                case 5:
                    CustomerActions.viewPendingTransactions(loggedInCustomerAccountNumber);
                    break;
                case 6:
                    System.out.println("Logging out...");
                    return;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }

}

