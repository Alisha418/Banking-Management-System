package bank;

public class WithdrawalLimitExceededException extends Exception {
    public WithdrawalLimitExceededException() {
        super("Withdrawal limit reached for this session. No more withdrawals allowed.");
    }

}
