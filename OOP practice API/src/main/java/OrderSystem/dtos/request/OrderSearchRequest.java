package OrderSystem.dtos.request;

import OrderSystem.entities.OrderStatus;
import OrderSystem.entities.PaymentMethod;

import java.time.LocalDateTime;

public class OrderSearchRequest {
    // filters
    private Long customerId;
    private OrderStatus status;
    private PaymentMethod paymentMethod;
    private LocalDateTime fromDate;
    private LocalDateTime toDate;

    // pagination & sorting
    private int page =0;
    private int size = 10;
    private String sortBy = "createdAt"; // mac dinh theo ngay tao
    private String sortDir = "desc"; // mac dinh theo moi nhat

    // getter
    public int getSize() {return size;}
    public int getPage() {return page;}
    public Long getCustomerId() { return customerId;}
    public OrderStatus getStatus() { return status;}
    public PaymentMethod getPaymentMethod() { return paymentMethod;}
    public LocalDateTime getFromDate() { return fromDate;}
    public String getSortBy() {return sortBy;}
    public String getSortDir() {return sortDir;}
    public LocalDateTime getToDate() { return toDate;}
}

