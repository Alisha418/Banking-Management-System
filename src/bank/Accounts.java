package bank;

import java.sql.SQLException;

public abstract class Accounts {
    protected int accountNumber;
    protected int userId;
    protected double balance;
    protected String accountType;

  
    public abstract void openAccount() throws SQLException;
    public abstract int getAccountNumber() throws SQLException;
    public abstract int generateAccountNo() throws SQLException;
    public abstract boolean accountExist(int accountNumber) throws SQLException;
    public abstract void displayAccountTable() throws SQLException;

}

