package OrderSystem.entities;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public final class OrderBuilder {
    private String orderId;
    private long customerId;
    private String customerName;
    private BigDecimal amount;
    private PaymentMethod paymentMethod;
    private BigDecimal feeAmount;
    private BigDecimal discountAmount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private OrderStatus orderStatus;

    public OrderBuilder orderId(final String orderId) {
        this.orderId = orderId;
        return this;
    }

    public OrderBuilder orderCustomerId(final long customerId) {
        this.customerId = customerId;
        return this;
    }

    public OrderBuilder customerName(final String customerName) {
        this.customerName = customerName;
        return this;
    }

    public OrderBuilder amount(final BigDecimal amount) {
        this.amount = amount;
        return this;
    }

    public OrderBuilder status(final OrderStatus orderStatus) {
        this.orderStatus = orderStatus;
        return this;
    }

    public OrderBuilder paymentMethod(final PaymentMethod paymentMethod) {
        this.paymentMethod = paymentMethod;
        return this;
    }

    public OrderBuilder feeAmount(final BigDecimal feeAmount) {
        this.feeAmount = feeAmount;
        return this;
    }

    public OrderBuilder discountAmount(final BigDecimal discountAmount) {
        this.discountAmount = discountAmount;
        return this;
    }

    public OrderBuilder createdAt(final LocalDateTime createdAt) {
        this.createdAt = createdAt;
        return this;
    }

    public OrderBuilder updatedAt(final LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
        return this;
    }

    public Order build() {
        return new Order(this);
    }

    // Getters for Order constructor
    public String getOrderId() { return this.orderId; }
    public long getCustomerId() { return this.customerId; }
    public String getCustomerName() { return this.customerName; }
    public BigDecimal getAmount() { return this.amount; }
    public PaymentMethod getPaymentMethod() { return this.paymentMethod; }
    public BigDecimal getFeeAmount() { return this.feeAmount; }
    public BigDecimal getDiscountAmount() { return this.discountAmount; }
    public OrderStatus getOrderStatus() { return this.orderStatus; }
    public LocalDateTime getCreatedAt() { return this.createdAt; }
    public LocalDateTime getUpdatedAt() { return this.updatedAt; }
}
