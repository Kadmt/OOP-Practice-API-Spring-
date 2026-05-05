package OrderSystem.dtos.response;

import OrderSystem.entities.OrderStatus;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class OrderCancelResponse {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
    private final String orderId;
    private final String confirmedMessage;
    private final String cancelTime;
    private final OrderStatus statusBefore;
    private final OrderStatus statusAfter;

    public OrderCancelResponse(
            final String orderId, 
            final String confirmedMessage, 
            final LocalDateTime cancelTime, 
            final OrderStatus statusBefore, 
            final OrderStatus statusAfter
    ) {
        this.orderId = orderId;
        this.statusAfter = statusAfter;
        this.statusBefore = statusBefore;
        this.confirmedMessage = confirmedMessage;
        this.cancelTime = (cancelTime != null ? cancelTime.format(FORMATTER) : "N/A");
    }

    public String getOrderId() { return this.orderId; }
    public OrderStatus getStatusBefore() { return this.statusBefore; }
    public OrderStatus getStatusAfter() { return this.statusAfter; }
    public String getCancelTime() { return this.cancelTime; }
    public String getConfirmedMessage() { return this.confirmedMessage; }
}
