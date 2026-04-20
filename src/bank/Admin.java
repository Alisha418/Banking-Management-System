
package bank;

import java.util.Scanner;

public class Admin {
    private String username = "admin"; // Default admin username
    private String password = "admin123"; // Default admin password

    public boolean login() {
        Scanner scanner = new Scanner(System.in);

        try {
            System.out.print("Enter username: ");
            String enteredUsername = scanner.nextLine();

            System.out.print("Enter password: ");
            String enteredPassword = scanner.nextLine();

            // Check if any field is left blank
            if (enteredUsername.isEmpty() || enteredPassword.isEmpty()) {
                throw new IllegalArgumentException("Both fields are required: username and password.");
            }

            // Verify credentials
            if (enteredUsername.equals(username) && enteredPassword.equals(password)) {
                System.out.println("Login successful! Welcome, Admin.");
                return true;
            } else {
                System.out.println("Invalid username or password. Please try again.");
                return false;
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
            return false;
        }
    }
}
