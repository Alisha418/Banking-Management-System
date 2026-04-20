package bank;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.*;
import java.util.InputMismatchException;
import java.util.Scanner;

public class TransactionForCurrent implements Transaction {

    private Connection connection;
    private Scanner scanner;
    private static final int MAX_WITHDRAW_ATTEMPTS = 3;
    private int withdrawAttempts = 0;
    private String securityPin;
    private boolean pinValid ;
    private double depositAmount ;
     private boolean validAmount ;
    private boolean transactionSuccess ;
   private double withdrawAmount;
   
    

  
    public TransactionForCurrent(Connection connection, Scanner scanner) {
        this.connection = connection;
        this.scanner = scanner;
        
    }
    private void log_Transaction(int accountNumber, double transactionAmount, String transactionSuccess, String transactionType) {
        File logFile = new File("transaction_log1.log");


        try {
            if (!logFile.exists()) {
                logFile.createNewFile();  
            }
        } catch (IOException e) {
            System.out.println("Error creating log file: " + e.getMessage());
        }

        try (FileWriter writer = new FileWriter(logFile, true);
             BufferedWriter bufferedWriter = new BufferedWriter(writer)) {

            String transactionDetails = String.format("Account Number: %d, Transaction Type: %s, Amount: %.2f, Status: %s, Timestamp: %s",
                    accountNumber, transactionType, transactionAmount, transactionSuccess, new Timestamp(System.currentTimeMillis()));

            bufferedWriter.write(transactionDetails);
            bufferedWriter.newLine(); 
            System.out.println("Transaction logged successfully to file.");
        } catch (IOException e) {
            System.out.println("Error logging transaction to file: " + e.getMessage());
        }
    }

    public void setSecurityPin(int accountNumber) throws SQLException {
       
        if (accountHasSecurityPin(accountNumber)) {
            System.out.println("Account already has a security PIN set.");
            return; 
        }

        //  Ask for the security PIN
       securityPin = null;
      pinValid = false;

        while (!pinValid) {
            System.out.print("Enter your desired security PIN: ");
            securityPin = scanner.next();

           
            if (securityPin.length() == 4) { 
                pinValid = true;
            } else {
                System.out.println("Invalid PIN. Please enter a 4-digit PIN.");
            }
        }

       
        try {
            String insertPinSQL = "INSERT INTO AccountSecurity (accountno, security_pin) VALUES (?, ?)";
            try (PreparedStatement preparedStatement = connection.prepareStatement(insertPinSQL)) {
                preparedStatement.setInt(1, accountNumber);
                preparedStatement.setString(2, securityPin);
                int rowsAffected = preparedStatement.executeUpdate();

                if (rowsAffected > 0) {
                    System.out.println("Security PIN successfully set for account number: " + accountNumber);
                } else {
                    System.out.println("Error setting security PIN. Please try again.");
                }
            }
        } catch (SQLException e) {
            System.out.println("Error inserting security PIN: " + e.getMessage());
            ErrorLogger.logTransactionError(accountNumber, e.getMessage());
        }
    }

    // Method to check if the account exists
    private boolean accountExists(int accountNumber) throws SQLException {
        String query = "SELECT COUNT(*) FROM Account WHERE accountno = ?";
        try (PreparedStatement ps = connection.prepareStatement(query)) {
            ps.setInt(1, accountNumber);
            ResultSet rs = ps.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        }
    }

  
    private boolean accountHasSecurityPin(int accountNumber) throws SQLException {
        String query = "SELECT COUNT(*) FROM AccountSecurity WHERE accountno = ?";
        try (PreparedStatement ps = connection.prepareStatement(query)) {
            ps.setInt(1, accountNumber);
            ResultSet rs = ps.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        }
    }

    
    // Method to validate the security PIN (for login or transaction purposes)
    private boolean validateSecurityPin(int accountNumber) throws SQLException {
        String enteredPin;
        boolean validPin = false;

       
        System.out.print("Enter your security PIN: ");
        enteredPin = scanner.next();

        String query = "SELECT security_pin FROM AccountSecurity WHERE accountno = ?";
        try (PreparedStatement ps = connection.prepareStatement(query)) {
            ps.setInt(1, accountNumber);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                String correctPin = rs.getString("security_pin");
                if (enteredPin.equals(correctPin)) {
                    validPin = true;
                    System.out.println("PIN validated successfully.");
                } else {
                    System.out.println("Incorrect PIN. Please try again.");
                }
            } else {
                System.out.println("No security PIN set for this account.");
            }
        }
        return validPin;
    }

    // Deposit method for current account
    public void deposit(int accountNumber) throws SQLException {
        // Step 2: Check if the account has a security PIN
        boolean pinSet = accountHasSecurityPin(accountNumber);
        if (!pinSet) {
            System.out.println("No security PIN set for this account. Please set one now.");
            setSecurityPin(accountNumber);
        }

        // Step 3: Validate security PIN
        boolean pinValid = false;
        int attempts = 0;

        while (!pinValid && attempts < 3) {
            try {
                if (!validateSecurityPin(accountNumber)) {
                    attempts++;
                    System.out.println("Incorrect PIN. Attempts remaining: " + (3 - attempts));
                    if (attempts == 3) {
                        throw new TooManyAttemptsException();
                    }
                } else {
                    pinValid = true;
                }
            } catch (TooManyAttemptsException e) {
               
                System.out.println(e.getMessage()); 
                ErrorLogger.logTransactionError(accountNumber, e.getMessage());
                logTransaction(accountNumber, "failed", "deposit");
                log_Transaction(accountNumber, 0, "failed", "deposit"); 
                return; 
            } catch (SQLException e) {
               
                System.out.println("Error validating PIN: " + e.getMessage());
                ErrorLogger.logTransactionError(accountNumber, e.getMessage());
                logTransaction(accountNumber, "failed", "deposit");
                log_Transaction(accountNumber, 0, "failed", "deposit"); 
                return; 
            }
        }


      

        // Step 4: Ask for the deposit amount and validate it
        depositAmount = 0;
        validAmount = false;

        while (!validAmount) {
            try {
                System.out.print("Enter deposit amount: ");
                depositAmount = scanner.nextDouble();

                if (depositAmount <= 0) {
                    System.out.println("Deposit amount must be greater than zero. Please try again.");
                } else {
                    validAmount = true;
                }
            } catch (InputMismatchException e) {
                System.out.println("Invalid input! Please enter a valid deposit amount.");
                ErrorLogger.logTransactionError(accountNumber, e.getMessage());
                scanner.nextLine();
            }
        }

        // Step 5: Fetch current balance from the Account table
        double currentBalance = 0;
        try {
            currentBalance = checkBalance(accountNumber);
        } catch (SQLException e) {
            System.out.println("Error fetching balance: " + e.getMessage());
            ErrorLogger.logTransactionError(accountNumber, e.getMessage());
            return;
        }

        // Step 6: Calculate the new balance and update it
        double newBalance = currentBalance + depositAmount;
         transactionSuccess = false;

        try {
            // Update balance in Account table
            String updateBalanceSQL = "UPDATE Account SET balance = ? WHERE accountno = ?";
            try (PreparedStatement preparedStatement = connection.prepareStatement(updateBalanceSQL)) {
                preparedStatement.setDouble(1, newBalance);
                preparedStatement.setInt(2, accountNumber);
                int rowsAffected = preparedStatement.executeUpdate();

                if (rowsAffected > 0) {
                    System.out.println("Deposit successful. New balance: " + newBalance);
                    transactionSuccess = true;
                } else {
                    System.out.println("Error updating balance. Please try again.");
                }
            }
        } catch (SQLException e) {
            System.out.println("Error updating balance: " + e.getMessage());
            ErrorLogger.logTransactionError(accountNumber, e.getMessage());
        }

     
        
 String transactionStatus = transactionSuccess ? "success" : "failed";
        
        // Log to the database
        logTransaction(accountNumber, transactionStatus, "deposit");

        // Log to the file
        log_Transaction(accountNumber, depositAmount, transactionStatus, "deposit");
    }


    
    public void withdraw(int accountNumber) throws SQLException {
       
        // Step 2: Check if the account has a security PIN
        if (!accountHasSecurityPin(accountNumber)) {
            System.out.println("No security PIN set for this account. Please set one now.");
            setSecurityPin(accountNumber);
        }

        // Step 3: Validate security PIN with attempts count
        boolean pinValid = false;
        int attempts = 0;

        while (!pinValid && attempts < 3) {
            try {
                if (!validateSecurityPin(accountNumber)) {
                    attempts++;
                    System.out.println("Incorrect PIN. Attempts remaining: " + (3 - attempts));
                    //write
                    if (attempts == 3) {
                        throw new TooManyAttemptsException();
                    }
                } else {
                    pinValid = true;
                }
            } catch (TooManyAttemptsException e) {
            	
                // Handle the TooManyAttemptsException when 3 failed attempts are reached
                System.out.println(e.getMessage()); 
                ErrorLogger.logTransactionError(accountNumber, e.getMessage());
                logTransaction(accountNumber, "failed", "deposit");
                log_Transaction(accountNumber, 0, "failed", "deposit");
                return; 
            } catch (SQLException e) {
            	
                // Handle any SQLException (like database errors during PIN validation)
                System.out.println("Error validating PIN: " + e.getMessage());
                ErrorLogger.logTransactionError(accountNumber, e.getMessage());
                logTransaction(accountNumber, "failed", "deposit");
                log_Transaction(accountNumber, 0, "failed", "deposit"); 
                return; 
            }
        }

                   
        // Step 4: Get withdraw amount with validation
        withdrawAmount = 0;
      validAmount = false;
        while (!validAmount) {
            try {
                System.out.print("Enter withdraw amount: ");
                withdrawAmount = scanner.nextDouble();

                if (withdrawAmount <= 0) {
                    System.out.println("Withdraw amount must be greater than zero.");
                } else {
                    validAmount = true;
                }
            } catch (InputMismatchException e) {
                System.out.println("Invalid input! Please enter a numeric value.");
                ErrorLogger.logTransactionError(accountNumber, e.getMessage());
                
                scanner.nextLine(); 
            }
        }

        // Step 5: Get current balance, validate against withdraw amount, calculate new balance, and update
        double currentBalance = checkBalance(accountNumber);
        if (withdrawAmount > currentBalance) {
        	 try {
     	        // Throw the custom exception if there are insufficient funds
     	        throw new InsufficientFundsException();
     	    } catch (InsufficientFundsException e) {
     	    	System.out.println(e.getMessage());
     	        
     	        logTransaction(accountNumber, "failed", "withdraw"); 
     	        log_Transaction(accountNumber, withdrawAmount, "failed", "withdraw");
     	        ErrorLogger.logTransactionError(accountNumber,e.getMessage());
     	        
     	        return;
     	    }
     	    
     }
        

        double newBalance = currentBalance - withdrawAmount;
        try {
            // Step 6: Update balance in Account table
            String updateBalanceSQL = "UPDATE Account SET balance = ? WHERE accountno = ?";
            try (PreparedStatement preparedStatement = connection.prepareStatement(updateBalanceSQL)) {
                preparedStatement.setDouble(1, newBalance);
                preparedStatement.setInt(2, accountNumber);
                int rowsAffected = preparedStatement.executeUpdate();

                if (rowsAffected > 0) {
                    System.out.println("Withdrawal successful. New balance: " + newBalance);
                    withdrawAttempts++; 
                    logTransaction(accountNumber, "failed", "withdraw"); 
                    log_Transaction(accountNumber, 0, "failed", "withdraw");
                 
                } else {
                    System.out.println("Error updating balance. Please try again.");
                    logTransaction(accountNumber, "failed", "withdraw"); 
                    log_Transaction(accountNumber, 0, "failed", "withdraw");
                 
                   
                }
            }
        } catch (SQLException e) {
            System.out.println("Error updating balance: " + e.getMessage());
            logTransaction(accountNumber, "failed", "withdraw"); 
            log_Transaction(accountNumber, 0, "failed", "withdraw");
            ErrorLogger.logTransactionError(accountNumber,e.getMessage());
            
            
        }
    }


   
    public double checkBalance(int accountNumber) throws SQLException {
        String query = "SELECT balance FROM Account WHERE accountno = ?";
        try (PreparedStatement ps = connection.prepareStatement(query)) {
            ps.setInt(1, accountNumber); 
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                return rs.getDouble("balance"); 
            } else {
                System.out.println("Account not found for account number: " + accountNumber);
                return 0.0;
            }
        }
    }
    private void logTransaction(int accountNumber, String status, String transactionType) {
        String sql = "INSERT INTO Transaction (accountno, status, transactiontype, transaction_date) VALUES (?, ?, ?, ?)";
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setInt(1, accountNumber);
            preparedStatement.setString(2, status);
            preparedStatement.setString(3, transactionType);
            preparedStatement.setTimestamp(4, new java.sql.Timestamp(System.currentTimeMillis())); // Get current timestamp
            preparedStatement.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Error logging transaction: " + e.getMessage());
            ErrorLogger.logTransactionError(accountNumber,e.getMessage());
        }
    }
    
    // Method to check the balance of a specific account with security pin validation
    public void checkBalanceWithAccountNumber(int accountNumber) throws SQLException {
        // Step 1: Validate if the account exists
        if (!accountExists(accountNumber)) {
            System.out.println("Invalid Account Number. Please check the account number and try again.");
            return;
        }

        // Step 2: Check if a security PIN is set; if not, prompt to set it
        if (!accountHasSecurityPin(accountNumber)) {
            System.out.println("No Security PIN found for this account.");
            setSecurityPin(accountNumber); // Setting security pin if not found
        }

        // Step 3: Validate the security PIN, prompting user to enter the correct PIN until validated
        if (!validateSecurityPin(accountNumber)) {
            System.out.println("Security PIN validation failed. Access denied.");
            return;
        }
        
        boolean pinValid = false;
        int attempts = 0;

        while (!pinValid && attempts < 3) {
            try {
                if (!validateSecurityPin(accountNumber)) {
                    attempts++;
                    System.out.println("Incorrect PIN. Attempts remaining: " + (3 - attempts));
                    if (attempts == 3) {
                        throw new TooManyAttemptsException();
                    }
                } else {
                    pinValid = true;
                }
            } catch (TooManyAttemptsException e) {
            	
                // Handle the TooManyAttemptsException when 3 failed attempts are reached
                System.out.println(e.getMessage()); 
                ErrorLogger.logTransactionError(accountNumber, e.getMessage());
                logTransaction(accountNumber, "failed", "deposit");
                log_Transaction(accountNumber, 0, "failed", "deposit"); 
                return; 
            } catch (SQLException e) {
                // Handle any SQLException (like database errors during PIN validation)
                System.out.println("Error validating PIN: " + e.getMessage());
                ErrorLogger.logTransactionError(accountNumber, e.getMessage());
                logTransaction(accountNumber, "failed", "deposit");
                log_Transaction(accountNumber, 0, "failed", "deposit");
                return;
            }
        }

                   
        if (!pinValid) {
            System.out.println("Balance cannot be checked due to invalid PIN entries.");
           
            return;
        }
        // Step 5: Retrieve and display balance if validations pass
        double balance = 0;
        try {
            balance = checkBalance(accountNumber);
            System.out.println("\n================ Account Details ================\n");
            System.out.println(" Account Number : " + accountNumber);
            System.out.printf(" Current Balance: %.2f\n", balance);
            System.out.println("\n================================================\n");
        } catch (SQLException e) {
            System.out.println("An error occurred while retrieving the balance: " + e.getMessage());
        }
    }
    public  void ViewTransactionHistory() {
        File logFile = new File("transaction_log1.log");

    
        if (!logFile.exists()) {
            System.out.println("* No transaction history found *");
            return;
        }

        Scanner scanner = null;

        try {
            scanner = new Scanner(logFile);
            System.out.println("* * * * * * * * * * * * * * * * * * * * * *");
            System.out.println("*       Transaction History Viewer       *");
            System.out.println("* * * * * * * * * * * * * * * * * * * * * *");
            System.out.println();

            // Read and print each line from the log file
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                System.out.println("* " + line); 
            }

            System.out.println();
            System.out.println("* * * * * * * * * * * * * * * * * * * * * *");
        } catch (FileNotFoundException e) {
            System.out.println("* Error reading transaction history: " + e.getMessage() + " *");
            ErrorLogger.logTransactionError( e.getMessage());
            
        } finally {
            // Ensure the scanner is closed
            if (scanner != null) {
                scanner.close();
            }
        }
    }
    
}
