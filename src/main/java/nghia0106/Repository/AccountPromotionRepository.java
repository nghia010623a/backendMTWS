package nghia0106.Repository;

import jakarta.transaction.Transactional;
import nghia0106.Entity.AccountPromotion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;

import java.util.List;
import java.util.Optional;

public interface AccountPromotionRepository extends JpaRepository<AccountPromotion, Long> {

    @Query("""
        SELECT ap FROM AccountPromotion ap
        JOIN FETCH ap.promotion p
        WHERE ap.account.accountId = :accountId
        AND ap.isUsed = false
        AND p.isActive = true
        AND p.endDate >= CURRENT_DATE
    """)
    List<AccountPromotion> findAvailableByAccountId(@Param("accountId") Long accountId);

    @Query("""
        SELECT ap FROM AccountPromotion ap
        WHERE ap.account.accountId = :accountId
        AND ap.promotion.code = :code
        AND ap.isUsed = false
    """)
    Optional<AccountPromotion> findUnusedByAccountAndCode(
            @Param("accountId") Long accountId,
            @Param("code") String code);

    @Modifying
    @Transactional
    @Query("""
        UPDATE AccountPromotion ap
        SET ap.isUsed = true, ap.usedAt = :usedAt
        WHERE ap.account.accountId = :accountId
        AND ap.promotion.code = :code
    """)
    int markAsUsed(
            @Param("accountId") Long accountId,
            @Param("code") String code,
            @Param("usedAt") LocalDateTime usedAt);
}
