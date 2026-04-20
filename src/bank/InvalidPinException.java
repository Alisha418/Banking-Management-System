package bank;

public class InvalidPinException extends Exception {
	
	public InvalidPinException() {
        super("Transaction could not be completed due to invalid PIN entries.");
    }
}	 



