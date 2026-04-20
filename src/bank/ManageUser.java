package bank;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Scanner;
import javax.swing.*;
import java.awt.*;
import javax.swing.table.DefaultTableModel;

public class ManageUser {
    private Connection connection;
    private Scanner scanner;
    private User user;

  
    public ManageUser(Connection connection, Scanner scanner) {
        this.connection = connection;
        this.scanner = scanner;
        this.user = new User(connection, scanner);
        
    }
//tables
    public void displayTables() {
        try {
           
            String userQuery = "SELECT * FROM User";
            PreparedStatement userStmt = connection.prepareStatement(userQuery);
            ResultSet userRs = userStmt.executeQuery();

           
            String userContactQuery = "SELECT * FROM UserContact";
            PreparedStatement userContactStmt = connection.prepareStatement(userContactQuery);
            ResultSet userContactRs = userContactStmt.executeQuery();

         
            DefaultTableModel userModel = buildTableModel(userRs);
            DefaultTableModel userContactModel = buildTableModel(userContactRs);

            // Create tables
            JTable userTable = new JTable(userModel);
            JTable userContactTable = new JTable(userContactModel);

            // Put tables in scroll panes for better visibility
            JScrollPane userScrollPane = new JScrollPane(userTable);
            JScrollPane userContactScrollPane = new JScrollPane(userContactTable);

            // Create a JFrame to display the tables
            JFrame frame = new JFrame("User and User Contact Information");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(800, 600);

            // Layout setup
            frame.setLayout(new BorderLayout());
            frame.add(userScrollPane, BorderLayout.NORTH);
            frame.add(userContactScrollPane, BorderLayout.CENTER);

            // Display the frame
            frame.setVisible(true);

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Error loading data: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Helper method to convert ResultSet into DefaultTableModel for JTable
    private DefaultTableModel buildTableModel(ResultSet rs) throws SQLException {
        ResultSetMetaData metaData = rs.getMetaData();
        int columnCount = metaData.getColumnCount();

        // Get column names
        String[] columnNames = new String[columnCount];
        for (int i = 1; i <= columnCount; i++) {
            columnNames[i - 1] = metaData.getColumnName(i);
        }

        // Get data rows
        ArrayList<Object[]> data = new ArrayList<>();
        while (rs.next()) {
            Object[] row = new Object[columnCount];
            for (int i = 1; i <= columnCount; i++) {
                row[i - 1] = rs.getObject(i);
            }
            data.add(row);
        }

        // Create the DefaultTableModel with data and column names
        return new DefaultTableModel(data.toArray(new Object[0][0]), columnNames);
    }
  
    // Method to manage the user signup and login process
    public void addUser() throws SQLException {
     

        try {
            System.out.println("--- User Management System ---");
            System.out.println("1. Signup");
            System.out.println("2. Login");
            System.out.print("Choose an option: ");
            int choice = scanner.nextInt();
            scanner.nextLine();

            if (choice == 1) {
                try {
                    // Call signup method and handle potential errors during signup
                    user.signup();
                    System.out.println("Now you can proceed to login.");
                    
                    // After successful signup, prompt the user to login
                    System.out.print("Would you like to log in now? (yes/no): ");
                    String response = scanner.nextLine();

                    if (response.equalsIgnoreCase("yes")) {
                        user.login();
                    } else {
                        System.out.println("You can log in anytime later.");
                    }
                } catch (IllegalArgumentException e) {
                    System.out.println("Input validation error during signup: " + e.getMessage());
                } catch (Exception e) {
                    System.out.println("Unexpected error during signup: " + e.getMessage());
                }

            } else if (choice == 2) {
                // Call login method if the user already has an account
                try {
                    // Attempt login
                    user.login();
                } catch (IllegalArgumentException e) {
                    System.out.println("Input validation error during login: " + e.getMessage());
                } catch (Exception e) {
                    System.out.println("Unexpected error during login: " + e.getMessage());
                }

            } else {
                // Handle invalid option input
                System.out.println("Invalid option. Please select either 1 (Signup) or 2 (Login).");
            }
        } 
        catch (IllegalArgumentException e) {
            System.out.println("Input validation error: " + e.getMessage());}
        catch (Exception e) {
            System.out.println("Unexpected error: " + e.getMessage());
            e.printStackTrace();
        }
    }
    public void deleteUser() throws SQLException {
        System.out.println("--- Delete User ---");
        System.out.print("Enter the User ID of the user you want to delete: ");
        int userId = scanner.nextInt();
        scanner.nextLine();

        // Check if the user exists in User table
        String checkQuery = "SELECT * FROM User WHERE userid = ?";
        try (PreparedStatement stmt = connection.prepareStatement(checkQuery)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                // User exists, proceed with deletion
                System.out.println("User found. Proceeding to delete...");

                // Delete from User table
                String deleteUserQuery = "DELETE FROM User WHERE userid = ?";
                try (PreparedStatement deleteUserStmt = connection.prepareStatement(deleteUserQuery)) {
                    deleteUserStmt.setInt(1, userId);
                    int rowsDeletedUser = deleteUserStmt.executeUpdate();

                    if (rowsDeletedUser > 0) {
                        System.out.println("User with ID " + userId + " deleted successfully from User table.");
                    } else {
                        System.out.println("Error deleting user from User table.");
                    }
                }
            } else {
                System.out.println("No user found with ID " + userId + ".");
            }
        } catch (SQLException e) {
            System.out.println("Database error during user deletion: " + e.getMessage());
            e.printStackTrace();
        }
    }
    public void updateUser() throws SQLException {
        System.out.println("--- Update User ---");
        System.out.print("Enter the User ID of the user you want to update: ");
        int userId = scanner.nextInt();
        scanner.nextLine();

        // Check if the user exists in the User table
        String checkQuery = "SELECT * FROM User WHERE userid = ?";
        try (PreparedStatement stmt = connection.prepareStatement(checkQuery)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                // User exists, proceed with updating
                System.out.println("User found. What would you like to update?");
                System.out.println("1. Full Name");
                System.out.println("2. Password");
                System.out.println("3. Email");
                System.out.print("Enter the number of the field you want to update: ");
                int choice = scanner.nextInt();
                scanner.nextLine(); 

                // Update fields based on user choice
                switch (choice) {
                    case 1:
                        System.out.print("Enter new Full Name: ");
                        String newFullName = scanner.nextLine().trim();
                        if (newFullName.isEmpty()) {
                            System.out.println("Full name cannot be empty.");
                            return;
                        }

                        String updateFullNameQuery = "UPDATE User SET fullname = ? WHERE userid = ?";
                        try (PreparedStatement updateFullNameStmt = connection.prepareStatement(updateFullNameQuery)) {
                            updateFullNameStmt.setString(1, newFullName);
                            updateFullNameStmt.setInt(2, userId);
                            int rowsUpdated = updateFullNameStmt.executeUpdate();
                            if (rowsUpdated > 0) {
                                System.out.println("User's full name updated successfully.");
                            } else {
                                System.out.println("Error updating full name.");
                            }
                        }
                        break;
                    case 2: // Update Password
                        System.out.print("Enter new Password: ");
                        String newPassword = scanner.nextLine().trim();
                        if (newPassword.isEmpty()) {
                            System.out.println("Password cannot be empty.");
                            return;
                        }
						/*
						 * if (newPassword.length() < 6) {
						 * System.out.println("Password must be at least 6 characters long."); return; }
						 */
                        String updatePasswordQuery = "UPDATE User SET password = ? WHERE userid = ?";
                        try (PreparedStatement updatePasswordStmt = connection.prepareStatement(updatePasswordQuery)) {
                            updatePasswordStmt.setString(1, newPassword);
                            updatePasswordStmt.setInt(2, userId);
                            int rowsUpdated = updatePasswordStmt.executeUpdate();
                            if (rowsUpdated > 0) {
                                System.out.println("User's password updated successfully.");
                            } else {
                                System.out.println("Error updating password.");
                            }
                        }
                        break;
                    case 3:
                        System.out.print("Enter new Email: ");
                        String newEmail = scanner.nextLine().trim();
                        if (newEmail.isEmpty()) {
                            System.out.println("Email cannot be empty.");
                            return;
                        }
						/*
						 * if (!newEmail.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
						 * System.out.println("Invalid email format."); return; }
						 */

                        String updateEmailQuery = "UPDATE UserContact SET email = ? WHERE userid = ?";
                        try (PreparedStatement updateEmailStmt = connection.prepareStatement(updateEmailQuery)) {
                            updateEmailStmt.setString(1, newEmail);
                            updateEmailStmt.setInt(2, userId);
                            int rowsUpdated = updateEmailStmt.executeUpdate();
                            if (rowsUpdated > 0) {
                                System.out.println("User's email updated successfully.");
                            } else {
                                System.out.println("Error updating email.");
                            }
                        }
                        break;
                    default:
                        System.out.println("Invalid choice. Please select a valid option.");
                        return;
                }

              

            } else {
                System.out.println("No user found with ID " + userId + ".");
            }
        } catch (SQLException e) {
            System.out.println("Database error during user update: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.out.println("An unexpected error occurred: " + e.getMessage());
            e.printStackTrace();
        }
    }



}
