package bank;

import java.sql.*;
import java.util.Scanner;

public class User {
    private Connection connection;
    private Scanner scanner;

    private int userId;
    private String fullName;
    private String password;
    private String email;

    // Constructor to initialize database connection and scanner
    public User(Connection connection, Scanner scanner) {
        this.connection = connection;
        this.scanner = scanner;
    }

    // Method for user signup
    public void signup() {
        try {
            // Get user details for signup
            System.out.print("Enter Full Name: ");
            fullName = scanner.nextLine();

            System.out.print("Enter Password: ");
            password = scanner.nextLine();

            System.out.print("Enter Email: ");
            email = scanner.nextLine();

            // Validate input fields
            if (fullName.isEmpty() || password.isEmpty() || email.isEmpty()) {
                throw new IllegalArgumentException("All fields are required: full name, password, and email.");
            }

            // Check if the email already exists in UserContact table
            String checkEmailQuery = "SELECT COUNT(*) FROM UserContact WHERE email = ?";
            try (PreparedStatement checkStmt = connection.prepareStatement(checkEmailQuery)) {
                checkStmt.setString(1, email);
                ResultSet rs = checkStmt.executeQuery();

                if (rs.next() && rs.getInt(1) > 0) {
                    System.out.println("This email is already registered. Please use a different email or log in.");
                    return; // Exit the signup method if email already exists
                }
            }

            // Insert user data into the User table
            String insertUserQuery = "INSERT INTO User (fullname, password) VALUES (?, ?)";
            try (PreparedStatement userStmt = connection.prepareStatement(insertUserQuery, Statement.RETURN_GENERATED_KEYS)) {
                userStmt.setString(1, fullName);
                userStmt.setString(2, password);
                userStmt.executeUpdate();

                // Retrieve the generated user ID
                ResultSet generatedKeys = userStmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    userId = generatedKeys.getInt(1);
                }
            }

            // Insert email into the UserContact table with the associated userId
            String insertContactQuery = "INSERT INTO UserContact (userid, email) VALUES (?, ?)";
            try (PreparedStatement contactStmt = connection.prepareStatement(insertContactQuery)) {
                contactStmt.setInt(1, userId);
                contactStmt.setString(2, email);
                contactStmt.executeUpdate();
            }

            System.out.println("Signup successful! You can now log in.");

        } catch (SQLException e) {
            System.out.println("Error during signup: " + e.getMessage());
            e.printStackTrace();
        } catch (IllegalArgumentException e) {
            System.out.println("Validation Error: " + e.getMessage());
        }
    }

    // Method for user login
    public void login() {
        try {
            // Get login details
            System.out.print("Enter Email: ");
            String enteredEmail = scanner.nextLine();

            System.out.print("Enter Password: ");
            String enteredPassword = scanner.nextLine();

            // Validate input fields
            if (enteredEmail.isEmpty() || enteredPassword.isEmpty()) {
                throw new IllegalArgumentException("Both email and password are required.");
            }

            // Verify credentials
            String loginQuery = "SELECT u.userid, u.fullname FROM User u "
                    + "JOIN UserContact uc ON u.userid = uc.userid "
                    + "WHERE uc.email = ? AND u.password = ?";

            try (PreparedStatement loginStmt = connection.prepareStatement(loginQuery)) {
                loginStmt.setString(1, enteredEmail);
                loginStmt.setString(2, enteredPassword);

                ResultSet rs = loginStmt.executeQuery();

                if (rs.next()) {
                    System.out.println("Login successful! Welcome, " + rs.getString("fullname"));
                } else {
                    System.out.println("Invalid email or password. Please try again or sign up if you're new.");
                }
            }

        } catch (SQLException e) {
            System.out.println("Error during login: " + e.getMessage());
            e.printStackTrace();
        } catch (IllegalArgumentException e) {
            System.out.println("Validation Error: " + e.getMessage());
        }
    }
}
