package OrderSystem.dtos.request;

import OrderSystem.entities.PaymentMethod;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;


public class OrderCreateRequest {
    private final Long customerId; // dùng final dam bảo tính bat bien cua du lieu
    private final String customerName;
    private final BigDecimal amount;
    private final PaymentMethod method;

    public OrderCreateRequest(long customerId, String customerName, BigDecimal amount, PaymentMethod paymentMethod) {
        this.customerId = customerId;
        this.customerName = customerName;
        this.amount = amount;
        this.method = paymentMethod;
    }

    //getter
    public String getCustomerName() {return customerName;}
    public BigDecimal getAmount() {return amount;}
    public PaymentMethod getMethod() {return method;}
    public Long getCustomerId() {return customerId;}


}
