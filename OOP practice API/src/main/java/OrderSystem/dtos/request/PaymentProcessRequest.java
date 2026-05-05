package OrderSystem.dtos.request;

import OrderSystem.entities.PaymentMethod;

import java.math.BigDecimal;

public class PaymentProcessRequest {
    private final String orderId;
    private final BigDecimal paymentAmount;
    private final PaymentMethod paymentMethod;

    public PaymentProcessRequest(String orderId, BigDecimal paymentAmount, PaymentMethod paymentMethod) {
        this.orderId = orderId;
        this.paymentAmount = paymentAmount;
        this.paymentMethod = paymentMethod;
    }

    public String getOrderId() {return orderId;}
    public BigDecimal getPaymentAmount() {return paymentAmount;}
    public PaymentMethod getPaymentMethod() {return paymentMethod;}
}
