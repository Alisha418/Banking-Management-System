package bank;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.Timestamp;

public class ErrorLogger {

    // Log levels
    public enum LogLevel {
        INFO,
        ERROR,
        DEBUG
    }

    // Method to log messages with different levels
    public static void log(LogLevel level, String message) {
        // Specify the log file path
        File logFile = new File("error.log");

        // Create the file if it doesn't exist
        try {
            if (!logFile.exists()) {
                logFile.createNewFile();
            }
        } catch (IOException e) {
            System.out.println("Error creating log file: " + e.getMessage());
        }

        // Get the current timestamp
        Timestamp timestamp = new Timestamp(System.currentTimeMillis());

        // Format the log message
        String logMessage = String.format("[%s] [%s] %s: %s", timestamp, level, Thread.currentThread().getName(), message);

        // Write the log message to the file
        try (FileWriter writer = new FileWriter(logFile, true); 
             BufferedWriter bufferedWriter = new BufferedWriter(writer)) {

            bufferedWriter.write(logMessage);
            bufferedWriter.newLine();  
            System.out.println("Log written to error.log");

        } catch (IOException e) {
            System.out.println("Error logging message: " + e.getMessage());
        }
    }

    // Method to log error specifically for transaction failures
    public static void logTransactionError(int accountNumber, String errorMessage) {
        String message = String.format("Transaction failed for Account Number: %d . Error: %s",
                                      accountNumber,  errorMessage);
        log(LogLevel.ERROR, message);
    }
    
    //overloading
    public static void logTransactionError( String errorMessage) {
        String message = String.format(". Error: %s",
                                       errorMessage);
        log(LogLevel.ERROR, message);
    }
    

    // Method to log informational messages (e.g., successful operations)
	/*
	 * public static void logInfo(String message) { log(LogLevel.INFO, message); }
	 * 
	 * // Method to log debugging messages (for development) public static void
	 * logDebug(String message) { log(LogLevel.DEBUG, message); }
	 */
}
