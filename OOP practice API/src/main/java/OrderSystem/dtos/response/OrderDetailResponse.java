package OrderSystem.dtos.response;
import OrderSystem.entities.OrderStatus;
import OrderSystem.entities.PaymentMethod;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class OrderDetailResponse {
    private String orderId;
    private long customerId;
    private String customerName;
    private BigDecimal amount;
    private PaymentMethod paymentMethod;
    private BigDecimal feeAmount;
    private BigDecimal discountAmount;
    private OrderStatus status;
    private String creatAt; // format to string
    private String updateAt; // formate to String

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public void setCustomerId(long customerId) {
        this.customerId = customerId;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public void setPaymentMethod(PaymentMethod paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public void setFeeAmount(BigDecimal feeAmount) {
        this.feeAmount = feeAmount;
    }

    public void setdisCountAmount(BigDecimal discountAmount) {
        this.discountAmount = discountAmount;
    }

    public void setStatus(OrderStatus status) {
        this.status=status;
    }

    public void setCreateAt(LocalDateTime createTime) {
        DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
        String dateOutput = createTime.format(outputFormatter);
        this.creatAt = dateOutput;
    }

    public void setUpdatedAt(LocalDateTime updateTime) {
        DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        String dateOutput = updateTime.format(outputFormatter);
        this.updateAt = dateOutput;
    }

}

