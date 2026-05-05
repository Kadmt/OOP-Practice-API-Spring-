package OrderSystem.service.payment;

import java.math.BigDecimal;

public class PaymentGatewayRequest {
    private final BigDecimal amount;
    private final String email;

    public PaymentGatewayRequest(BigDecimal amount, String email) {
        this.amount = amount;
        this.email = email;
    }

    public String getEmail() { return email; }
    public BigDecimal getAmount() { return amount; }
}
