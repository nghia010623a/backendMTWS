package nghia0106.Repository;

import jakarta.transaction.Transactional;
import nghia0106.Entity.Address;
import nghia0106.Entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;

public interface paymentRepo extends JpaRepository<Payment,Long> {
    @Query("SELECT p FROM Payment p WHERE p.order.orderId = :orderId")
    Optional<Payment> findByOrderId(@Param("orderId") Long orderId);

    @Modifying
    @Transactional
    @Query("""
        UPDATE Payment p
        SET p.paymentStatus = :status, p.transactionId = :transactionId, p.paymentDate = :paymentDate
        WHERE p.order.orderId = :orderId
    """)
    int updatePaymentStatus(
            @Param("orderId") Long orderId,
            @Param("status") String status,
            @Param("transactionId") Integer transactionId,
            @Param("paymentDate") LocalDateTime paymentDate
    );
}
