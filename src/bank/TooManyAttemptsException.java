package bank;

public class TooManyAttemptsException extends Exception {
	 public TooManyAttemptsException() {
		  super("Transaction failed due to too many incorrect attempts.");
	    }
}
