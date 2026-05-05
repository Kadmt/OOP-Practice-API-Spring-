package OrderSystem.exception.business;
import OrderSystem.entities.OrderStatus;

public class OrderNotCancelException extends RuntimeException{
    private final String orderId;
    private final OrderStatus currentStatus;
    private final String reason;

    public OrderNotCancelException(String orderId, String reason, OrderStatus currentstatus) {
        super(String.format("Can not cancel order: %s. Current status: %s. Reason: %s", orderId, currentstatus, reason));
        this.orderId = orderId;
        this.currentStatus = currentstatus;
        this.reason = reason;
    }

    public String getOrderId() { return orderId; }
    public OrderStatus getCurrentStatus() { return currentStatus; }
    public String getReason() { return reason; }
}
