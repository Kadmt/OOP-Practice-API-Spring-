package OrderSystem.service;

import OrderSystem.dtos.request.OrderCreateRequest;
import OrderSystem.dtos.request.OrderSearchRequest;
import OrderSystem.dtos.response.OrderCancelResponse;
import OrderSystem.dtos.response.OrderDetailResponse;
import OrderSystem.dtos.response.PageResponse;
import OrderSystem.entities.Order;
import OrderSystem.entities.OrderBuilder;
import OrderSystem.entities.OrderStatus;
import OrderSystem.exception.business.OrderNotCancelException;
import OrderSystem.exception.business.OrderNotFoundException;
import OrderSystem.infrastructure.DatabasePool;
import OrderSystem.repository.OrderRepository;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

public final class OrderServiceImplementation {
    private static final String DEFAULT_CANCEL_REASON = "Customer initiated cancellation";
    private static final int MAX_REASON_LENGTH = 500;
    private final OrderRepository repository;

    public OrderServiceImplementation(final OrderRepository repository) {
        this.repository = repository;
    }

    public Order createOrder(final OrderCreateRequest request) throws SQLException {
        this.validateCreateRequest(request);
        final Order newOrder = this.buildNewOrder(request);
        this.executeCreateTransaction(newOrder);
        return newOrder;
    }

    private void validateCreateRequest(final OrderCreateRequest request) {
        if (request.getAmount() == null || request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }
        if (request.getCustomerId() == null || request.getCustomerName() == null || request.getCustomerName().isEmpty()) {
            throw new IllegalArgumentException("Customer information is required");
        }
    }

    private Order buildNewOrder(final OrderCreateRequest request) {
        final String uniqueId = "ORD-" + UUID.randomUUID().toString();
        return new OrderBuilder()
                .customerName(request.getCustomerName())
                .orderId(uniqueId)
                .orderCustomerId(request.getCustomerId())
                .amount(request.getAmount())
                .build();
    }

    private void executeCreateTransaction(final Order newOrder) throws SQLException {
        try (Connection conn = DatabasePool.getWriteConnection()) {
            conn.setAutoCommit(false);
            try {
                this.repository.save(conn, newOrder);
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public List<Order> getAllOrder() {
        return this.repository.findAll();
    }

    public void removeOrder(final String orderId) {
        this.repository.delete(orderId);
    }

    public OrderDetailResponse getOrderDetail(final String orderId) {
        if (orderId == null || orderId.trim().isEmpty()) {
            throw new IllegalArgumentException("Order ID is required");
        }
        return this.repository.findDetailById(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found: " + orderId));
    }

    public PageResponse<Order> getListOrder(final OrderSearchRequest request) {
        return this.repository.searchOrders(request)
                .orElse(new PageResponse<>(List.of(), 0, request.getPage(), request.getSize()));
    }

    public OrderCancelResponse cancelOrder(final String orderId, final String reason) throws SQLException {
        try (Connection conn = DatabasePool.getWriteConnection()) {
            conn.setAutoCommit(false); // bat dau transaction
            try {
                Order order = this.repository.findById(orderId).orElseThrow(() -> new OrderNotFoundException("Not found order with id: " + orderId));
                // validate
                this.validateCancelRequest(order, reason);
                final OrderStatus statusBefore = order.getOrderStatus();
                final String finalReason = this.getFinalReason(reason);

                // update information
                order.setStatus(OrderStatus.CANCELLED);
                this.repository.updateStatusandReason(order.getOrderId(), order.getOrderStatus(), finalReason, conn);
                conn.commit();
                return new OrderCancelResponse(order.getOrderId(), "Success", order.getUpdatedAt(), statusBefore, order.getOrderStatus());
            } catch (Exception e) {
                conn.rollback();
                System.err.println("Occuring rollback");
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }

    }

    private void validateCancelRequest(final Order order, final String reason) {
        if (reason != null && reason.length() > MAX_REASON_LENGTH) {
            throw new IllegalArgumentException("Reason exceeds maximum length of " + MAX_REASON_LENGTH);
        }
        if (order.getOrderStatus() != OrderStatus.PENDING) {
            throw new OrderNotCancelException(order.getOrderId(), "Only pending orders can be cancelled", order.getOrderStatus());
        }
    }

    private String getFinalReason(final String reason) {
        return (reason == null || reason.isBlank()) ? DEFAULT_CANCEL_REASON : reason;
    }

    private void executeCancelTransaction(final Order order, final String reason) throws SQLException {
        order.setStatus(OrderStatus.CANCELLED);
        try (Connection conn = DatabasePool.getWriteConnection()) {
            conn.setAutoCommit(false);
            try {
                this.repository.updateStatusandReason(order.getOrderId(), order.getOrderStatus(), reason, conn);
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }
}
