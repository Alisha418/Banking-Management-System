package bank;
import java.sql.*;
import java.util.InputMismatchException;
import java.util.Scanner;

public class SavingAccount extends Accounts {

    private Connection connection;
    private Scanner scanner;
    private  int userId = -1;
    private double initialBalance = -1;

    // Constructor to initialize database connection and scanner
    public SavingAccount(Connection connection, Scanner scanner) {
        this.connection = connection;
        this.scanner = scanner;
    }

    // Method to open a Saving Account
    @Override
    public void openAccount() {
      

        // Get User ID from user input
        System.out.println("--- Open Saving Account ---");
        try {
            System.out.print("Enter your User ID: ");
            userId = scanner.nextInt();
            scanner.nextLine(); // consume newline

            // Check if the user exists
            if (!userExists(userId)) {
                System.out.println("User does not exist. Please sign up before creating an account.");
                return;
            }

            // Get initial balance from user input
            System.out.print("Enter initial balance for the Saving Account: ");
            try {
                initialBalance = scanner.nextDouble();
            } catch (InputMismatchException e) {
                System.out.println("Invalid input for balance. Please enter a valid number.");
                scanner.nextLine(); // clear invalid input
                return;
            }

            if (initialBalance < 0) {
                System.out.println("Initial balance cannot be negative.");
                return;
            }

           
            this.accountNumber = generateAccountNo();

            // Insert the Saving Account details into the Account table
            String insertAccountQuery = "INSERT INTO Account (userid, balance, account_type) VALUES (?, ?, ?)";
            try (PreparedStatement pstmt = connection.prepareStatement(insertAccountQuery)) {
                pstmt.setInt(1, userId);
                pstmt.setDouble(2, initialBalance);
                pstmt.setString(3, "savings");
                int rowsInserted = pstmt.executeUpdate();

                if (rowsInserted > 0) {
                    System.out.println("Saving Account created successfully with Account Number: " + accountNumber);
                } else {
                    System.out.println("Error creating Saving Account.");
                }
            } catch (SQLException e) {
                System.out.println("Database error during account creation: " + e.getMessage());
                e.printStackTrace();
            }

        } catch (InputMismatchException e) {
            System.out.println("Invalid input. Please enter a valid integer for User ID.");
            scanner.nextLine(); 
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
            e.printStackTrace();
        }
    }

 
    @Override
    public int getAccountNumber() throws SQLException {
        return this.generateAccountNo();
    }

    // Method to check if the account exists
    public boolean accountExists(int accountNo) throws SQLException {
        String query = "SELECT * FROM Account WHERE accountno = ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, accountNo);
            ResultSet rs = stmt.executeQuery();
            return rs.next();
        }
    }

    // Method to generate a new account number (e.g., based on the highest saving account number)
    @Override
    public int generateAccountNo() throws SQLException {
        String query = "SELECT MAX(accountno) FROM Account";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) + 1;  // Increment the maximum account number by 1
            }
            return 1; // If no accounts exist, start with account number 1
        }
    }

    // Helper method to check if user exists in the User table
    private boolean userExists(int userId) throws SQLException {
        String userQuery = "SELECT * FROM User WHERE userid = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(userQuery)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            return rs.next(); 
        }
    }

    @Override
    public boolean accountExist(int accountNumber) throws SQLException {
      
        return false;
    }
    @Override
    public void displayAccountTable() throws SQLException {
        String query = "SELECT accountno, userid, balance, account_type FROM Account WHERE account_type = 'savings'";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            ResultSet rs = stmt.executeQuery();

            // Displaying the account data in table format
            System.out.println("+----------------+------------+------------+----------------+");
            System.out.println("| Account Number | User ID    | Balance    | Account Type   |");
            System.out.println("+----------------+------------+------------+----------------+");

            while (rs.next()) {
                int accountNumber = rs.getInt("accountno");
                int userId = rs.getInt("userid");
                double balance = rs.getDouble("balance");
                String accountType = rs.getString("account_type");

                System.out.printf("| %-14d | %-10d | %-10.2f | %-14s |\n", accountNumber, userId, balance, accountType);
            }

            System.out.println("+----------------+------------+------------+----------------+");

        } catch (SQLException e) {
            System.out.println("Error displaying accounts: " + e.getMessage());
        }
    }
}
