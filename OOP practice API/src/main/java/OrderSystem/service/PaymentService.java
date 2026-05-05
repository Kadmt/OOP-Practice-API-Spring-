package OrderSystem.service;

import OrderSystem.adapter.PaymentGatewayFactory;
import OrderSystem.service.payment.PaymentGateway;
import OrderSystem.service.payment.PaymentGatewayRequest;
import OrderSystem.service.payment.PaymentGatewayResult;
import OrderSystem.dtos.request.PaymentProcessRequest;
import OrderSystem.dtos.response.PaymentProcessResponse;
import OrderSystem.entities.Order;
import OrderSystem.entities.OrderStatus;
import OrderSystem.exception.business.IllegalOrderStatusException;
import OrderSystem.exception.business.InvalidPaymentAmountException;
import OrderSystem.exception.business.OrderNotFoundException;
import OrderSystem.infrastructure.DatabasePool;
import OrderSystem.repository.OrderRepository;

import java.sql.Connection;
import java.sql.SQLException;

public class PaymentService {
    private final OrderRepository repository;

    public PaymentService(OrderRepository repository) {
        this.repository = repository;
    }

    public PaymentProcessResponse processPayment(PaymentProcessRequest request) throws SQLException {
        // 1. Lấy connection từ Pool (Dùng Write Connection vì có thể update status)
        try (Connection conn = DatabasePool.getWriteConnection()) {
            conn.setAutoCommit(false); // Bắt đầu transaction để đảm bảo tính nhất quán
            try {
                // 3. Validate nghiệp vụ
                Order order = validatePayment(request);
                // 4. Gọi Port (Adapter Pattern)
                PaymentGatewayResult result = callPaymentGateway(request, order);
                // 5. Cập nhật trạng thái nếu thành công
                if (result.isSuccess()) {
                    repository.updateStatusandReason(order.getOrderId(), OrderStatus.SUCCESS, "Thanh toán thành công qua " + request.getPaymentMethod(), conn);
                    conn.commit(); // Commit transaction
                } else {
                    // Ở đây ta rollback vì không có thay đổi DB nào
                    conn.rollback();
                }
                // 6. Trả về Response cho Client
                return new PaymentProcessResponse(
                        order.getOrderId(),
                        result.getTransactionId(),
                        result.isSuccess(),
                        result.getMessage()
                );
            } catch (Exception e) {
                conn.rollback(); // Rollback nếu có bất kỳ lỗi nào xảy ra
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    private Order validatePayment(PaymentProcessRequest request) {
        Order order = repository.findById(request.getOrderId()).orElseThrow(() -> new OrderNotFoundException("Can not found order with: " + request.getOrderId()));
        if (order.getOrderStatus() != OrderStatus.PENDING) {
            throw new IllegalOrderStatusException("Đơn hàng đã được xử lý (Trạng thái: " + order.getOrderStatus() + ")");
        }
        // Kiểm tra số tiền khớp 100%
        if (order.getAmount().compareTo(request.getPaymentAmount()) != 0) {
            throw new InvalidPaymentAmountException("Số tiền thanh toán (" + request.getPaymentAmount() +
                    ") không khớp với giá trị đơn hàng (" + order.getAmount() + ")");
        }
        return order;

    }
    private PaymentGatewayResult callPaymentGateway(PaymentProcessRequest request, Order order) {
        PaymentGateway gateway = PaymentGatewayFactory.getGateway(request.getPaymentMethod());
        // Chuẩn bị request cho Gateway
        PaymentGatewayRequest gatewayRequest = new PaymentGatewayRequest(
                order.getAmount(),
                "customer@example.com" // Giả lập email khách hàng
        );
        PaymentGatewayResult result = gateway.process(gatewayRequest);
        return result;
    }
}
