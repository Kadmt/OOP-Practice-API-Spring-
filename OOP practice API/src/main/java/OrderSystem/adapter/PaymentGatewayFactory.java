package OrderSystem.adapter;

import OrderSystem.service.payment.PaymentGateway;
import OrderSystem.entities.PaymentMethod;

public class PaymentGatewayFactory {
    private static final AdvancedPaymentMethod advancedPaymentMethod = new AdvancedPaymentMethod();

    public static PaymentGateway getGateway(PaymentMethod method) {
        return switch (method) {
            case MOMO -> new MoMoAdapter(advancedPaymentMethod);
            case VNPAY -> new VnPayAdapter(advancedPaymentMethod);
            case ZALOPAY -> new ZaloAdapter(advancedPaymentMethod);
            default -> new ExternalPaymentAdapter();
        };
    }
}
