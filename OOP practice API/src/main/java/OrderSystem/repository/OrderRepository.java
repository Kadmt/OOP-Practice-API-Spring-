package OrderSystem.repository;

import OrderSystem.dtos.request.OrderSearchRequest;
import OrderSystem.dtos.response.OrderDetailResponse;
import OrderSystem.dtos.response.PageResponse;
import OrderSystem.entities.Order;
import OrderSystem.entities.OrderStatus;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface OrderRepository {
    // save order
    void save(Order order) throws SQLException;

    // Save order with existing connection (for transactions)
    void save(Connection conn, Order order) throws SQLException;

    Optional<Order> findById(String id);

    Optional<OrderDetailResponse> findDetailById(String id);

    Optional<PageResponse> searchOrders(OrderSearchRequest request);

    List<Order> findAll();

    void delete(String id);

    void updateStatusandReason(String orderId, OrderStatus status, String reason, Connection connection) throws SQLException;
}
