package OrderSystem.adapter;

import OrderSystem.service.payment.PaymentGateway;
import OrderSystem.service.payment.PaymentGatewayRequest;
import OrderSystem.service.payment.PaymentGatewayResult;
import java.util.UUID;

public class VnPayAdapter implements PaymentGateway {
    private final AdvancedPaymentMethod advancedPay;

    public VnPayAdapter(AdvancedPaymentMethod advancedPay) {
        this.advancedPay = advancedPay;
    }

    @Override
    public PaymentGatewayResult process(PaymentGatewayRequest request) {
        advancedPay.VNPay(request.getAmount());
        String txnId = "VNP-" + UUID.randomUUID().toString().substring(0, 8);
        return new PaymentGatewayResult(txnId, true, "Thanh toán thành công qua VnPay");
    }
}
