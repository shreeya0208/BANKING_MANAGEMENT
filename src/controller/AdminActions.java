package controller;
import model.DatabaseConnection;
import model.CustomerAccountManager;



import java.sql.*;
import java.util.Scanner;
import java.sql.PreparedStatement;
import java.util.LinkedList;
import java.util.Queue;

public class AdminActions {


    private static LinkedList<String> accountOperations = new LinkedList<>();


    private static Queue<String> customerRequests = new LinkedList<>();


    public static BinarySearchTree accountTree = new BinarySearchTree();


    public static void createCustomerAccount(Scanner scanner) {
        System.out.println("---- Create Customer Account ----");

        System.out.print("Enter full name: ");
        String name = scanner.nextLine();

        System.out.print("Enter date of birth (YYYY-MM-DD): ");
        String dobInput = scanner.nextLine();
        Date dob = Date.valueOf(dobInput);

        System.out.print("Enter address: ");
        String address = scanner.nextLine();

        System.out.print("Set password: ");
        String password = scanner.nextLine();

        System.out.print("Enter initial deposit: ");
        double initialDeposit = scanner.nextDouble();
        scanner.nextLine();


        String accountNumber = generateAccountNumber();



        if (CustomerAccountManager.checkUsernameExists(accountNumber)) {
            System.out.println("Generated account number already exists. Please try again.");
        } else {
            CustomerAccountManager.insertCustomerAccount(accountNumber, password, name, dob, address, initialDeposit);
            System.out.println("Account Number: " + accountNumber);


            accountOperations.add("Account created for: " + accountNumber);
            accountTree.insert(accountNumber);
        }
    }


    public static String generateAccountNumber() {

        long accountNumber = Math.abs((long) (Math.random() * 10000000000L));
        return String.valueOf(accountNumber);
    }


    public static void viewCustomerAccounts(Scanner scanner) {
        System.out.println("\n--- Customer Accounts ---");

        String query = "SELECT account_number, name, dob, address, balance FROM customer";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            boolean found = false;

            while (rs.next()) {
                found = true;
                System.out.println("===============================");
                System.out.println("Account Number: " + rs.getString("account_number"));
                System.out.println("Name: " + rs.getString("name"));
                System.out.println("Date of Birth: " + rs.getDate("dob"));
                System.out.println("Address: " + rs.getString("address"));
                System.out.println("Balance: ₹" + rs.getDouble("balance"));
                System.out.println("===============================");
            }

            if (!found) {
                System.out.println("No customer accounts found.");
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving customer accounts.");
            e.printStackTrace();
        }
    }




    public static void depositMoney(Scanner scanner) {
        System.out.print("Enter customer account number: ");
        String accountNumber = scanner.nextLine();
        if (!accountTree.search(accountNumber)) {
            System.out.println("Account does not exist in the system.");
            return;
        }

        System.out.print("Enter amount to deposit: ");
        double amount = scanner.nextDouble();
        scanner.nextLine();
        CustomerAccountManager.depositMoney(accountNumber, amount);


        accountOperations.add("Deposited ₹" + amount + " to account: " + accountNumber);
    }


    public static void withdrawMoney(Scanner scanner) {

        System.out.print("Enter Account Number: ");
        String accountNumber = scanner.nextLine();
        if (!accountTree.search(accountNumber)) {
            System.out.println("Account does not exist in the system.");
            return;
        }

        System.out.print("Enter amount to withdraw: ");
        double amount = scanner.nextDouble();
        scanner.nextLine(); // consume newline

        try {
            Connection conn = DatabaseConnection.getConnection();

            // Check current balance
            String checkSql = "SELECT balance FROM customer WHERE account_number = ?";
            PreparedStatement checkStmt = conn.prepareStatement(checkSql);
            checkStmt.setString(1, accountNumber);
            ResultSet rs = checkStmt.executeQuery();

            if (rs.next()) {
                double currentBalance = rs.getDouble("balance");

                if (amount <= 0) {
                    System.out.println("Amount must be greater than zero.");
                } else if (amount > currentBalance) {
                    System.out.println("Insufficient balance.");
                } else {

                    double newBalance = currentBalance - amount;
                    String updateSql = "UPDATE customer SET balance = ? WHERE account_number = ?";
                    PreparedStatement updateStmt = conn.prepareStatement(updateSql);
                    updateStmt.setDouble(1, newBalance);
                    updateStmt.setString(2, accountNumber);
                    int rows = updateStmt.executeUpdate();

                    if (rows > 0) {
                        System.out.println("Withdrawal successful. New balance: ₹" + newBalance);
                    } else {
                        System.out.println("Withdrawal failed.");
                    }
                }
            } else {
                System.out.println("Account not found.");
            }

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }


        accountOperations.add("Withdrew ₹" + amount + " from account: " + accountNumber);
    }


    public static void updateCustomerAccount(Scanner scanner) {
        try {
            System.out.print("Enter customer account number to update: ");
            String accountNumber = scanner.nextLine();

            System.out.print("Enter new name: ");
            String name = scanner.nextLine();

            System.out.print("Enter new date of birth (YYYY-MM-DD): ");
            String dobInput = scanner.nextLine();
            Date dob = dobInput.trim().isEmpty() ? null : Date.valueOf(dobInput);

            System.out.print("Enter new address: ");
            String address = scanner.nextLine();

            CustomerAccountManager.updateAccountDetails(accountNumber, name, dob, address);


            accountOperations.add("Updated account for: " + accountNumber);

        } catch (Exception e) {
            System.out.println("Invalid input. Please try again.");
            e.printStackTrace();
        }
    }


    public static void deleteCustomerAccount(Scanner scanner) {
        System.out.print("Enter customer account number to delete: ");
        String accountNumber = scanner.nextLine();
        accountTree.remove(accountNumber);
        CustomerAccountManager.deleteCustomerAccount(accountNumber);



        accountOperations.add("Deleted account: " + accountNumber);
    }


    public static class BinarySearchTree {
        private Node root;

       public class Node {
            String accountNumber;
            Node left, right;

             Node(String accountNumber) {
                this.accountNumber = accountNumber;
                left = right = null;
            }
        }



        public void insert(String accountNumber) {
            root = insertRec(root, accountNumber);
        }

        private Node insertRec(Node root, String accountNumber) {
            if (root == null) {
                root = new Node(accountNumber);
                return root;
            }
            if (accountNumber.compareTo(root.accountNumber) < 0)
                root.left = insertRec(root.left, accountNumber);
            else if (accountNumber.compareTo(root.accountNumber) > 0)
                root.right = insertRec(root.right, accountNumber);
            return root;
        }


        public boolean search(String accountNumber) {
            return searchRec(root, accountNumber) != null;
        }

        private Node searchRec(Node root, String accountNumber) {
            if (root == null || root.accountNumber.equals(accountNumber))
                return root;
            if (accountNumber.compareTo(root.accountNumber) < 0)
                return searchRec(root.left, accountNumber);
            return searchRec(root.right, accountNumber);
        }

        public void remove(String accountNumber) {
            root = removeRec(root, accountNumber);
        }


        private Node removeRec(Node root, String accountNumber) {
            // Base case: If the tree is empty
            if (root == null) {
                return root;
            }


            if (accountNumber.compareTo(root.accountNumber) < 0) {
                root.left = removeRec(root.left, accountNumber);
            }

            else if (accountNumber.compareTo(root.accountNumber) > 0) {
                root.right = removeRec(root.right, accountNumber);
            }

            else {

                if (root.left == null && root.right == null) {
                    return null;
                }

                else if (root.left == null) {
                    return root.right;
                } else if (root.right == null) {
                    return root.left;
                }

                else {

                    Node successor = findMin(root.right);

                    root.accountNumber = successor.accountNumber;

                    root.right = removeRec(root.right, successor.accountNumber);
                }
            }

            return root;
        }


        private Node findMin(Node root) {
            while (root.left != null) {
                root = root.left;
            }
            return root;
        }

    }

}
