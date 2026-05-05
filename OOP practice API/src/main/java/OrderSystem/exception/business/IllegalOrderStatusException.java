package OrderSystem.exception.business;

import OrderSystem.entities.OrderStatus;

public class IllegalOrderStatusException extends RuntimeException {
    public IllegalOrderStatusException(OrderStatus status) {
        super("Order is in an invalid state for this operation: " + status);
    }

    public IllegalOrderStatusException(String message) {
        super(message);
    }
}
