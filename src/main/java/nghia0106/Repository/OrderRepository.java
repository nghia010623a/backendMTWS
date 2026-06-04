package nghia0106.Repository;

import jakarta.transaction.Transactional;
import nghia0106.Entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
public interface OrderRepository extends JpaRepository<Order, Long> {

    @Query("""
        SELECT o FROM Order o
        LEFT JOIN FETCH o.orderDetails od
        LEFT JOIN FETCH od.product
        LEFT JOIN FETCH o.address
        LEFT JOIN FETCH o.promotion
        WHERE o.account.accountId = :accountId
        ORDER BY o.orderDate DESC
    """)
    List<Order> findAllByAccountIdWithDetails(@Param("accountId") Long accountId);

    @Query("""
        SELECT o FROM Order o
        LEFT JOIN FETCH o.orderDetails od
        LEFT JOIN FETCH od.product
        LEFT JOIN FETCH o.address
        WHERE o.orderId = :orderId
    """)
    Optional<Order> findByIdWithDetails(@Param("orderId") Long orderId);

    @Modifying
    @Transactional
    @Query("UPDATE Order o SET o.status = :status WHERE o.orderId = :orderId")
    int updateStatus(@Param("orderId") Long orderId, @Param("status") String status);

    @Query("""
        SELECT o FROM Order o
        WHERE LOWER(o.status) = LOWER(:status)
        ORDER BY o.orderDate DESC
    """)
    List<Order> findByStatus(@Param("status") String status);
    @Query("SELECT SUM(o.amount) FROM Order o WHERE DATE(o.orderDate) = :date")
    Double sumAmountByOrderDate(@Param("date") LocalDate date);

    @Query("""
        SELECT COALESCE(SUM(o.amount), 0)
        FROM Order o
        WHERE o.orderDate >= :start AND o.orderDate < :end
        AND (o.status IS NULL OR LOWER(o.status) <> 'cancelled')
    """)
    BigDecimal sumAmountBetween(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Query("""
        SELECT COUNT(o)
        FROM Order o
        WHERE o.orderDate >= :start AND o.orderDate < :end
        AND (o.status IS NULL OR LOWER(o.status) <> 'cancelled')
    """)
    long countOrdersBetween(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
}
