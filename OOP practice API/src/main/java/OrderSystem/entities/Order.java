package OrderSystem.entities;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public final class Order {
    private final String orderId;
    private final long customerId;
    private final String customerName;
    private final BigDecimal amount;
    private final PaymentMethod paymentMethod;
    private final BigDecimal feeAmount;
    private final BigDecimal discountAmount;
    private OrderStatus status;
    private LocalDateTime updatedAt;
    private final LocalDateTime createdAt;

    public Order(final OrderBuilder builder) {
        this.orderId = builder.getOrderId();
        this.customerId = builder.getCustomerId();
        this.customerName = builder.getCustomerName();
        this.amount = builder.getAmount();
        this.paymentMethod = builder.getPaymentMethod();
        this.feeAmount = builder.getFeeAmount() != null ? builder.getFeeAmount() : BigDecimal.ZERO;
        this.discountAmount = builder.getDiscountAmount() != null ? builder.getDiscountAmount() : BigDecimal.ZERO;
        this.status = builder.getOrderStatus() != null ? builder.getOrderStatus() : OrderStatus.PENDING;
        this.createdAt = builder.getCreatedAt() != null ? builder.getCreatedAt() : LocalDateTime.now();
        this.updatedAt = builder.getUpdatedAt() != null ? builder.getUpdatedAt() : LocalDateTime.now();
    }

    public String getOrderId() {
        return this.orderId;
    }

    public long getCustomerId() {
        return this.customerId;
    }

    public String getCustomerName() {
        return this.customerName;
    }

    public BigDecimal getAmount() {
        return this.amount;
    }

    public PaymentMethod getPaymentMethod() {
        return this.paymentMethod;
    }

    public BigDecimal getFeeAmount() {
        return this.feeAmount;
    }

    public BigDecimal getDiscountAmount() {
        return this.discountAmount;
    }

    public OrderStatus getOrderStatus() {
        return this.status;
    }

    public LocalDateTime getCreatedAt() {
        return this.createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return this.updatedAt;
    }

    public void setStatus(final OrderStatus status) {
        this.status = status;
        this.updatedAt = LocalDateTime.now();
    }
}
