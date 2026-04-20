package bank;

import java.sql.SQLException;

public interface Transaction {

    // Method to deposit funds into an account
    void deposit(int accountNumber) throws SQLException;

    // Method to withdraw funds from an account
    void withdraw(int accountNumber) throws SQLException;

    // Method to check the current balance of an account
    void checkBalanceWithAccountNumber(int accountNumber) throws SQLException;
    void ViewTransactionHistory();
    //void logTransaction(int accountNumber, String status, String transactionType);
}

