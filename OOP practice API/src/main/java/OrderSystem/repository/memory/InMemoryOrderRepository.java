package OrderSystem.repository.memory;//package OrderSystem.repository.memory;
//
//import java.sql.Connection;
//import java.sql.SQLException;
//import java.util.ArrayList;
//import java.util.List;
//import java.util.Map;
//import java.util.Optional;
//import java.util.concurrent.ConcurrentHashMap;
//import OrderSystem.dtos.request.OrderSearchRequest;
//import OrderSystem.dtos.response.OrderDetailResponse;
//import OrderSystem.dtos.response.PageResponse;
//import OrderSystem.entities.Order;
//import OrderSystem.entities.OrderStatus;
//import OrderSystem.repository.OrderRepository;
//
//import java.sql.Connection;
//import java.sql.SQLException;
//import java.util.*;
//import java.util.concurrent.ConcurrentHashMap;
//
//public class InMemoryOrderRepository implements OrderRepository {
//    // use HashMap for high volume of access
//    private final Map<String, Order> database = new ConcurrentHashMap<>();
//
//    @Override
//    public void save(Order order) throws SQLException {
//        database.put(order.getorderId(), order);
//        System.out.println("Saved order (Memory)");
//    }
//
//    @Override
//    public void save(Connection conn, Order order) throws SQLException {
//        // Transactions are not supported for memory repository but we still implement it
//        save(order);
//    }
//
//    @Override
//    public List<Order> findAll() {
//        return new ArrayList<>(database.values());
//    }
//
//    @Override
//    public Optional<Order> findById(String orderId) {
//        return Optional.ofNullable(database.get(orderId));
//    }
//
//    @Override
//    public Optional<OrderDetailResponse> findDetailById(String id) {
//        return findById(id).map(this::mapToOrderDetailResponse);
//    }
//
//    @Override
//    public Optional<PageResponse> searchOrders(OrderSearchRequest request) {
//        List<Order> allOrders = new ArrayList<>(database.values());
//
//        // filtering
//        List<Order> filteredOrders = allOrders.stream()
//                .filter(o -> request.getCustomerId() == null || o.getCustomerId() == request.getCustomerId())
//                .filter(o -> request.getStatus() == null || o.getOrderStatus() == request.getStatus())
//                .filter(o -> request.getPaymentMethod() == null || o.getPaymentMethod() == request.getPaymentMethod())
//                .filter(o -> request.getFromDate() == null || !o.getCreatedAt().isBefore(request.getFromDate()))
//                .filter(o -> request.getToDate() == null || !o.getCreatedAt().isAfter(request.getToDate()))
//                .toList();
//
//        // sorting
//        Comparator<Order> comparator = getOrderComparator(request.getSortBy(), request.getSortDir());
//
//        // Pagination
//        int pageSize = Math.min(request.getSize(), 100);
//        int pageNum = Math.max(request.getPage(), 0);
//        List<Order> pagedContent = filteredOrders.stream()
//                .sorted(comparator)
//                .skip((long) pageNum * pageSize)
//                .limit(pageSize)
//                .toList();
//
//        return Optional.of(new PageResponse<>(pagedContent, filteredOrders.size(), pageNum, pageSize));
//    }
//
//    @Override
//    public void cancelOrder(String orderId, String reason) {
//
//    }
//
//    private Comparator<Order> getOrderComparator(String sortBy, String sortDir) {
//        Comparator<Order> comp = switch (sortBy != null ? sortBy : "createdAt") {
//            case "amount" -> Comparator.comparing(Order::getAmount);
//            case "createdAt" -> Comparator.comparing(Order::getCreatedAt);
//            case "customerName" -> Comparator.comparing(Order::getCustomerName);
//            default -> Comparator.comparing(Order::getCreatedAt);
//        };
//        return "desc".equalsIgnoreCase(sortDir) ? comp.reversed() : comp;
//    }
//
//    private OrderDetailResponse mapToOrderDetailResponse(Order order) {
//        OrderDetailResponse response = new OrderDetailResponse();
//        response.setOrderId(order.getOrderId());
//        response.setCustomerId(order.getCustomerId());
//        response.setCustomerName(order.getCustomerName());
//        response.setAmount(order.getAmount());
//        response.setPaymentMethod(order.getPaymentMethod());
//        response.setFeeAmount(order.getFeeAmount());
//        response.setdisCountAmount(order.getDiscountAmount());
//        response.setStatus(order.getOrderStatus());
//        response.setCreateAt(order.getCreatedAt());
//        response.setUpdatedAt(order.getUpdatedAt());
//        return response;
//    }
//
//    @Override
//    public void updateStatusandReason(String orderId, OrderStatus status, String reason ) {
//
//    }
//
//    @Override
//    public void delete(String orderId) {
//        if (database.containsKey(orderId)) {
//            database.remove(orderId);
//            System.out.println("deleted successfully");
//        } else {
//            System.out.println("not available in database");
//        }
//    }
//}
