package OrderSystem;

import OrderSystem.dtos.request.OrderCreateRequest;
import OrderSystem.entities.Order;
import OrderSystem.entities.PaymentMethod;
import OrderSystem.infrastructure.DatabasePool;
import OrderSystem.repository.OrderRepository;
import OrderSystem.repository.jdbc.JdbcOrderRepository;
import OrderSystem.service.OrderServiceImplementation;
import com.sun.security.jgss.GSSUtil;

import java.math.BigDecimal;
import java.sql.SQLException;

public class Main{
     public static void main(String[] args) throws Exception{

         try {
             OrderRepository jdbcRepo = new JdbcOrderRepository();
             OrderServiceImplementation service = new OrderServiceImplementation(jdbcRepo);
             OrderCreateRequest request = new OrderCreateRequest(234, "kad", BigDecimal.valueOf(2000000000),  PaymentMethod.MOMO  );
             // thuc thi nghiep vu
             System.out.println("dang tao don hang");
             Order newOrder = service.createOrder(request);
             System.out.println("tạo đơn hàng thành công");
             System.out.println("Mã đơn hàng: " + newOrder.getOrderId());
         } catch (SQLException e) {
             System.out.println("Lỗi kết nối database");
             e.printStackTrace();
         } catch (Exception e) {
             System.out.println("Có lỗi xảy ra: " + e.getMessage());
             e.printStackTrace();
         } finally {
             DatabasePool.shutdown();
         }


     }



}
