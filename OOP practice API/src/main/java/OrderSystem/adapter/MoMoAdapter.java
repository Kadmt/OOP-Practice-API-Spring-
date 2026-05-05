package OrderSystem.adapter;

import OrderSystem.service.payment.PaymentGateway;
import OrderSystem.service.payment.PaymentGatewayRequest;
import OrderSystem.service.payment.PaymentGatewayResult;
import java.util.UUID;

public class MoMoAdapter implements PaymentGateway {
    private final AdvancedPaymentMethod advancedPay;

    public MoMoAdapter(AdvancedPaymentMethod advancedPay) {
        this.advancedPay = advancedPay;
    }

    @Override
    public PaymentGatewayResult process(PaymentGatewayRequest request) {
        advancedPay.MoMoPay(request.getAmount());
        String txnId = "MOMO-" + UUID.randomUUID().toString().substring(0, 8);
        return new PaymentGatewayResult(txnId, true, "Thanh toán thành công qua MoMo");
    }
}
