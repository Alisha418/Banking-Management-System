package bank;

public class InsufficientFundsException extends Exception {
    public InsufficientFundsException() {
        super("Insufficient funds. Transaction failed.");
    }
}
	
