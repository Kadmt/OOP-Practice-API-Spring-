package OrderSystem.repository.jdbc;

import OrderSystem.dtos.request.OrderSearchRequest;
import OrderSystem.dtos.response.OrderDetailResponse;
import OrderSystem.dtos.response.PageResponse;
import OrderSystem.entities.Order;
import OrderSystem.entities.OrderBuilder;
import OrderSystem.entities.OrderStatus;
import OrderSystem.entities.PaymentMethod;
import OrderSystem.infrastructure.DatabasePool;
import OrderSystem.repository.OrderRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class JdbcOrderRepository implements OrderRepository {

    private static final String INSERT_SQL = "INSERT INTO orders (order_id, customer_id, customer_name, amount, payment_method, " +
            "fee_amount, discount_amount, status, created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String UPDATE_STATUS_SQL = "UPDATE orders SET status = ?, cancel_reason = ?, updated_at = NOW() WHERE order_id = ?";

    private static final String FIND_BY_ID_SQL = "SELECT * FROM orders WHERE order_id = ?";

    private static final String COUNT_SQL = "SELECT COUNT(*) FROM orders WHERE 1=1";

    @Override
    public void save(final Order order) throws SQLException {
        try (Connection conn = DatabasePool.getWriteConnection()) {
            this.save(conn, order);
        }
    }

    @Override
    public void save(final Connection conn, final Order order) throws SQLException {
        try (PreparedStatement stmt = conn.prepareStatement(INSERT_SQL)) {
            this.setSaveParameters(stmt, order);
            stmt.executeUpdate();
        }
    }

    private void setSaveParameters(final PreparedStatement stmt, final Order order) throws SQLException {
        int index = 1;
        stmt.setString(index++, order.getOrderId());
        stmt.setLong(index++, order.getCustomerId());
        stmt.setString(index++, order.getCustomerName());
        stmt.setBigDecimal(index++, order.getAmount());
        stmt.setString(index++, order.getPaymentMethod() != null ? order.getPaymentMethod().name() : null);
        stmt.setBigDecimal(index++, order.getFeeAmount());
        stmt.setBigDecimal(index++, order.getDiscountAmount());
        stmt.setString(index++, order.getOrderStatus() != null ? order.getOrderStatus().name() : null);
        stmt.setTimestamp(index++, Timestamp.valueOf(order.getCreatedAt()));
        stmt.setTimestamp(index++, Timestamp.valueOf(order.getUpdatedAt()));
    }

    @Override
    public void updateStatusandReason(final String orderId, final OrderStatus status, final String reason, final Connection conn) throws SQLException {
        try (PreparedStatement statement = conn.prepareStatement(UPDATE_STATUS_SQL)) {
            statement.setString(1, status.name());
            statement.setString(2, reason);
            statement.setString(3, orderId);
            if (statement.executeUpdate() == 0) {
                throw new SQLException("Update failed: no order found with ID " + orderId);
            }
        }
    }

    @Override
    public Optional<Order> findById(final String id) {
        try (Connection conn = DatabasePool.getReadConnection();
             PreparedStatement stmt = conn.prepareStatement(FIND_BY_ID_SQL)) {
            stmt.setString(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? Optional.of(this.mapResultSetToOrder(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching order by ID", e);
        }
    }

    @Override
    public Optional<OrderDetailResponse> findDetailById(final String id) {
        return this.findById(id).map(this::mapToDetailResponse);
    }

    private OrderDetailResponse mapToDetailResponse(final Order order) {
        final OrderDetailResponse response = new OrderDetailResponse();
        response.setOrderId(order.getOrderId());
        response.setCustomerId(order.getCustomerId());
        response.setCustomerName(order.getCustomerName());
        response.setAmount(order.getAmount());
        response.setPaymentMethod(order.getPaymentMethod());
        response.setFeeAmount(order.getFeeAmount());
        response.setdisCountAmount(order.getDiscountAmount());
        response.setStatus(order.getOrderStatus());
        response.setCreateAt(order.getCreatedAt());
        response.setUpdatedAt(order.getUpdatedAt());
        return response;
    }

    @Override
    public Optional<PageResponse> searchOrders(final OrderSearchRequest request) {
        final StringBuilder sql = new StringBuilder("SELECT * FROM orders WHERE 1=1");
        final List<Object> params = new ArrayList<>();

        this.applyFilters(sql, params, request);
        this.applySortingAndPagination(sql, params, request);

        try (Connection conn = DatabasePool.getReadConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            this.setStatementParameters(stmt, params);
            try (ResultSet rs = stmt.executeQuery()) {
                final List<Order> orders = new ArrayList<>();
                while (rs.next()) {
                    orders.add(this.mapResultSetToOrder(rs));
                }
                return Optional.of(new PageResponse<>(orders, this.countTotalOrders(request), request.getPage(), request.getSize()));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error searching orders", e);
        }
    }

    private void applyFilters(final StringBuilder sql, final List<Object> params, final OrderSearchRequest request) {
        if (request.getCustomerId() != null) {
            sql.append(" AND customer_id = ?");
            params.add(request.getCustomerId());
        }
        if (request.getStatus() != null) {
            sql.append(" AND status = ?");
            params.add(request.getStatus().name());
        }
        if (request.getFromDate() != null) {
            sql.append(" AND created_at >= ?");
            params.add(Timestamp.valueOf(request.getFromDate()));
        }
        if (request.getToDate() != null) {
            sql.append(" AND created_at <= ?");
            params.add(Timestamp.valueOf(request.getToDate()));
        }
    }

    private void applySortingAndPagination(final StringBuilder sql, final List<Object> params, final OrderSearchRequest request) {
        final String sortDir = "ASC".equalsIgnoreCase(request.getSortDir()) ? "ASC" : "DESC";
        final String sortBy = "createdAt".equalsIgnoreCase(request.getSortBy()) ? "created_at" : request.getSortBy();
        sql.append(" ORDER BY ").append(sortBy).append(" ").append(sortDir);
        sql.append(" LIMIT ? OFFSET ?");
        params.add(request.getSize());
        params.add(request.getPage() * request.getSize());
    }

    private void setStatementParameters(final PreparedStatement stmt, final List<Object> params) throws SQLException {
        for (int i = 0; i < params.size(); i++) {
            stmt.setObject(i + 1, params.get(i));
        }
    }

    private long countTotalOrders(final OrderSearchRequest request) {
        final StringBuilder sql = new StringBuilder(COUNT_SQL);
        final List<Object> params = new ArrayList<>();
        this.applyFilters(sql, params, request);

        try (Connection conn = DatabasePool.getReadConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            this.setStatementParameters(stmt, params);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? rs.getLong(1) : 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error counting orders", e);
        }
    }

    private Order mapResultSetToOrder(final ResultSet rs) throws SQLException {
        return new OrderBuilder()
                .orderId(rs.getString("order_id"))
                .orderCustomerId(rs.getLong("customer_id"))
                .customerName(rs.getString("customer_name"))
                .amount(rs.getBigDecimal("amount"))
                .paymentMethod(rs.getString("payment_method") != null ? PaymentMethod.valueOf(rs.getString("payment_method")) : null)
                .feeAmount(rs.getBigDecimal("fee_amount"))
                .discountAmount(rs.getBigDecimal("discount_amount"))
                .status(rs.getString("status") != null ? OrderStatus.valueOf(rs.getString("status")) : null)
                .createdAt(rs.getTimestamp("created_at").toLocalDateTime())
                .updatedAt(rs.getTimestamp("updated_at").toLocalDateTime())
                .build();
    }

    @Override
    public List<Order> findAll() {
        return new ArrayList<>();
    }

    @Override
    public void delete(final String id) {
        // Implementation for delete
    }
}
