package OrderSystem.service.payment;

public interface PaymentGateway {
    PaymentGatewayResult process(PaymentGatewayRequest request);
}
