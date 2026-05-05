package OrderSystem.adapter;

import OrderSystem.service.payment.PaymentGateway;
import OrderSystem.service.payment.PaymentGatewayRequest;
import OrderSystem.service.payment.PaymentGatewayResult;
import java.util.UUID;

public class ExternalPaymentAdapter implements PaymentGateway {

    @Override
    public PaymentGatewayResult process(PaymentGatewayRequest request) {
        String txnId = "EXT-" + UUID.randomUUID().toString().substring(0, 8);
        return new PaymentGatewayResult(txnId, true, "Thanh toán thành công qua cổng ngoại vi");
    }
}
