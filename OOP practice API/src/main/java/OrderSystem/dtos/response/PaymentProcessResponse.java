package OrderSystem.dtos.response;

public class PaymentProcessResponse {
    private final String orderId;
    private final String transactionId;
    private final boolean isSuccess;
    private final String message;

    public PaymentProcessResponse(String orderId, String transactionId, boolean isSuccess, String message) {
        this.orderId = orderId;
        this.transactionId = transactionId;
        this.isSuccess = isSuccess;
        this.message = message;
    }

    public String getOrderId() {
        return orderId;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public boolean isSuccess() {
        return isSuccess;
    }

    public String getMessage() {
        return message;
    }
}
