package nghia0106.Repository;

import jakarta.transaction.Transactional;
import nghia0106.Entity.OrderDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface OrderDetailRepository extends JpaRepository<OrderDetail,Long> {
    @Query("""
    SELECT od FROM OrderDetail od
    LEFT JOIN FETCH od.product p
    LEFT JOIN FETCH p.images
    WHERE od.order.orderId = :orderId
""")
    List<OrderDetail> findByOrderId(@Param("orderId") Long orderId);

    @Modifying
    @Transactional
    @Query("DELETE FROM OrderDetail od WHERE od.order.orderId = :orderId")
    void deleteByOrderId(@Param("orderId") Long orderId);

    @Query(value = """
            SELECT p.productName AS productName,
                   COALESCE(SUM(od.price * od.quantity), 0) AS revenue,
                   COALESCE(SUM(od.quantity), 0) AS quantity
            FROM order_details od
            JOIN orders o ON o.order_id = od.order_id
            JOIN products p ON p.product_id = od.product_id
            WHERE o.orderDate >= :start AND o.orderDate < :end
              AND (o.status IS NULL OR LOWER(o.status) <> 'cancelled')
            GROUP BY p.product_id, p.productName
            ORDER BY revenue DESC
            LIMIT 10
            """, nativeQuery = true)
    List<Object[]> revenueByProduct(@Param("start") LocalDateTime start,
                                    @Param("end") LocalDateTime end);
}
