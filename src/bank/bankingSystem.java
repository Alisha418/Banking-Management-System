package bank;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.InputMismatchException;
import java.util.Scanner;

public class bankingSystem {
    private static final String DB_URL = "jdbc:mysql://localhost:3306/banking";
    private static final String USER = "root";
    private static final String PASSWORD = "admin";

    public static void main(String[] args) {
        Connection connection = null;
        Scanner scanner = new Scanner(System.in);

        try {
            // Register JDBC driver
            Class.forName("com.mysql.cj.jdbc.Driver");

            // Open a connection
            System.out.println("Connecting to database...");
            connection = DriverManager.getConnection(DB_URL, USER, PASSWORD);
            System.out.println("Successfully connected to MySQL!");

           
            Admin admin = new Admin();
            User user = new User(connection, scanner);
            ManageUser manageUser = new ManageUser(connection, scanner);
            Accounts saving = new SavingAccount(connection, scanner);
            Accounts currentAccount = new CurrentAccount(connection, scanner);
            TransactionForSaving transactionForSaving = new TransactionForSaving(connection, scanner);
            TransactionForCurrent transactionForCurrent = new TransactionForCurrent(connection, scanner);

          
            System.out.println("Admin Login Required:");
            boolean isAuthenticated = false;
            while (!isAuthenticated) {
                isAuthenticated = admin.login();
            }

            // Main Menu
            boolean exit = false;
            while (!exit) {
                System.out.println("\n--- Banking System Menu ---");
                System.out.println("\n--- Users Menu ---");
                System.out.println("1. ---Add Users---");
                System.out.println("2. ---Delete User---");
                System.out.println("3. ---Update User---");
                System.out.println("4. ---Display Tables of Users---");
                System.out.println("\n--- Account Menu ---");
                System.out.println("5. Create new Account");
                System.out.println("\n--- Transaction Menu ---");
                System.out.println("6. ---Deposit Account---");
                System.out.println("7. ---Withdraw Account---");
                System.out.println("8. ---CheckbalancewithAccount---");
                System.out.println("9. ---ViewTransactionHistory---");
                System.out.println("10. ---Exit---");

                System.out.print("Select an option: ");
                try {
                    int choice = scanner.nextInt();
                    scanner.nextLine();  

                    switch (choice) {
                        case 1:
                            manageUser.addUser(); // Add user functionality
                            break;
                        case 2:
                            manageUser.deleteUser(); // Delete user functionality
                            break;
                        case 3:
                            manageUser.updateUser(); // Update user functionality
                            break;
                        case 4:
                            manageUser.displayTables();
                            break;
                        case 5:
                            System.out.println("Which type of account do you want to open?");
                            System.out.println("1. Saving");
                            System.out.println("2. Current");
                            System.out.print("Select an option: ");
                            int choice1 = scanner.nextInt();
                            scanner.nextLine(); 

                            switch (choice1) {
                                case 1:
                                    saving.openAccount(); 
                                    saving.displayAccountTable();
                                    break;
                                case 2:
                                    currentAccount.openAccount(); 
                                    currentAccount.displayAccountTable();
                                    break;
                                default:
                                    System.out.println("Invalid choice for account type.");
                                    break;
                            }
                            break;
                        case 6:
                            System.out.print("Enter account number: ");
                            int accountNumber = scanner.nextInt();
                            scanner.nextLine(); 

                            String accountType = getAccountType(accountNumber, connection);

                            if (accountType != null) {
                                if (accountType.equalsIgnoreCase("savings")) {
                                    transactionForSaving.deposit(accountNumber);
                                } else if (accountType.equalsIgnoreCase("current")) {
                                    transactionForCurrent.deposit(accountNumber);
                                } else {
                                    System.out.println("Unknown account type.");
                                }
                            } else {
                                System.out.println("Account not found.");
                            }
                            break;
                        case 7:
                            System.out.print("Enter account number: ");
                            int accountNumber1 = scanner.nextInt();
                            scanner.nextLine(); 

                            String accountType1 = getAccountType(accountNumber1, connection);

                            if (accountType1 != null) {
                                if (accountType1.equalsIgnoreCase("savings")) {
                                    transactionForSaving.withdraw(accountNumber1);
                                } else if (accountType1.equalsIgnoreCase("current")) {
                                    try {
                                        transactionForCurrent.withdraw(accountNumber1);
                                    } catch (SQLException e) {
                                        System.out.println(e.getMessage());
                                    }
                                } else {
                                    System.out.println("Unknown account type.");
                                }
                            } else {
                                System.out.println("Account not found.");
                            }
                            break;
                        case 8:
                            System.out.print("Enter account number: ");
                            int accountNumber2 = scanner.nextInt();
                            scanner.nextLine(); 

                            String accountType2 = getAccountType(accountNumber2, connection);

                            if (accountType2 != null) {
                                if (accountType2.equalsIgnoreCase("savings")) {
                                    transactionForSaving.checkBalanceWithAccountNumber(accountNumber2);
                                } else if (accountType2.equalsIgnoreCase("current")) {
                                    transactionForCurrent.checkBalanceWithAccountNumber(accountNumber2);
                                } else {
                                    System.out.println("Unknown account type.");
                                }
                            } else {
                                System.out.println("Account not found.");
                            }
                            break;
                        case 9:
                            transactionForSaving.ViewTransactionHistory();
                            break;
                        case 10:
                            System.out.println("Exiting system. Goodbye!");
                            exit = true;
                            break;
                        default:
                            System.out.println("Invalid option. Please try again.");
                            break;
                    }
                } catch (InputMismatchException e) {
                    System.out.println("Input error: " + e.getMessage());
                    scanner.nextLine();  
                }
            }
        } catch (SQLException e) {
            System.out.println("SQLException: " + e.getMessage());
            e.printStackTrace();
        } catch (ClassNotFoundException e) {
            System.out.println("ClassNotFoundException: JDBC Driver not found.");
            e.printStackTrace();
        } finally {
            try {
                if (connection != null) connection.close();
                scanner.close();
            } catch (SQLException se) {
                se.printStackTrace();
            }
        }
    }

    


        
    private static String getAccountType(int accountNumber, Connection connection) {
        String query = "SELECT account_type FROM Account WHERE accountno = ?";
        try (PreparedStatement ps = connection.prepareStatement(query)) {
            ps.setInt(1, accountNumber);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getString("account_type");
            }
        } catch (SQLException e) {
            System.out.println("Error fetching account type: " + e.getMessage());
        }
        return null; 
    }
}

