package nghia0106.Repository;

import nghia0106.Entity.Address;
import nghia0106.Entity.OrderStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface orderStatusHistoryRepo extends JpaRepository<OrderStatusHistory,Long> {
    @Query("""
        SELECT h FROM OrderStatusHistory h
        WHERE h.order.orderId = :orderId
        ORDER BY h.changedAt ASC
    """)
    List<OrderStatusHistory> findByOrderId(@Param("orderId") Long orderId);
}
