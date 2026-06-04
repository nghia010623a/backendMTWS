package nghia0106.Repository;

import jakarta.transaction.Transactional;
import nghia0106.Entity.AccountPromotion;
import nghia0106.Entity.Promotion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface promotionRepo extends JpaRepository<Promotion,Long> {
    @Query("""
        SELECT p FROM Promotion p
        WHERE p.code = :code
          AND p.isActive = true
          AND p.quantity > 0
          AND p.startDate <= CURRENT_DATE
          AND p.endDate >= CURRENT_DATE
    """)
    Optional<Promotion> findActiveByCode(@Param("code") String code);

    @Query("""
        SELECT p FROM Promotion p
        WHERE p.code = :code
          AND p.isActive = true
          AND p.quantity > 0
          AND p.startDate <= CURRENT_DATE
          AND p.endDate >= CURRENT_DATE
          AND (
              p.applyToAll = true
              OR EXISTS (
                  SELECT ap.id FROM AccountPromotion ap
                  WHERE ap.account.accountId = :accountId
                    AND ap.promotion = p
                    AND ap.isUsed = false
              )
          )
    """)
    Optional<Promotion> findEligibleByCodeForAccount(@Param("accountId") Long accountId,
                                                     @Param("code") String code);

    @Query("""
        SELECT p FROM Promotion p
        WHERE p.isActive = true
          AND p.quantity > 0
          AND p.startDate <= CURRENT_DATE
          AND p.endDate >= CURRENT_DATE
          AND (
              p.applyToAll = true
              OR EXISTS (
                  SELECT ap.id FROM AccountPromotion ap
                  WHERE ap.account.accountId = :accountId
                    AND ap.promotion = p
                    AND ap.isUsed = false
              )
          )
        ORDER BY p.endDate ASC, p.promotionId DESC
    """)
    List<Promotion> findAvailableForAccount(@Param("accountId") Long accountId);

    @Modifying
    @Transactional
    @Query("UPDATE Promotion p SET p.quantity = p.quantity - 1 WHERE p.promotionId = :id AND p.quantity > 0")
    int decrementQuantity(@Param("id") Long id);
}
