package OrderSystem.adapter;

import OrderSystem.service.payment.PaymentGateway;
import OrderSystem.service.payment.PaymentGatewayRequest;
import OrderSystem.service.payment.PaymentGatewayResult;
import java.util.UUID;

public class ZaloAdapter implements PaymentGateway {
    private final AdvancedPaymentMethod advancedPay;

    public ZaloAdapter(AdvancedPaymentMethod advancedPay) {
        this.advancedPay = advancedPay;
    }

    @Override
    public PaymentGatewayResult process(PaymentGatewayRequest request) {
        advancedPay.ZaloPay(request.getAmount());
        String txnId = "ZALO-" + UUID.randomUUID().toString().substring(0, 8);
        return new PaymentGatewayResult(txnId, true, "Thanh toán thành công qua ZaloPay");
    }
}
