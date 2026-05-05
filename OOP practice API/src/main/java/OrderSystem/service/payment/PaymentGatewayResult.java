package OrderSystem.service.payment;

public class PaymentGatewayResult {
    private final String transactionId;
    private final boolean isSuccess;
    private final String message;

    public PaymentGatewayResult(String transactionId, boolean isSuccess, String message) {
        this.transactionId = transactionId;
        this.isSuccess = isSuccess;
        this.message = message;
    }

    public String getTransactionId() { return transactionId; }
    public boolean isSuccess() { return isSuccess; }
    public String getMessage() { return message; }
}
