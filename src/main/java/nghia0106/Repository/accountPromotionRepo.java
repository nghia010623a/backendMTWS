package nghia0106.Repository;

import jakarta.transaction.Transactional;
import nghia0106.Entity.AccountPromotion;
import nghia0106.Interface.IAccountVoucher;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface accountPromotionRepo extends JpaRepository<AccountPromotion,Long> {

        @Modifying // BẮT BUỘC: Để báo đây là lệnh thay đổi dữ liệu
        @Transactional
        @Query(
                value = "Insert into account_promotions (account_id,promotion_id) value(:accountId,1)",
            nativeQuery = true
    )
    void voucherWelcome(Long accountId);
    @Query(
            value = "SELECT p.code AS code, p.discountPercent AS discountPercent " +
                    "FROM account_promotions a " +
                    "INNER JOIN promotions p ON a.promotion_id = p.promotion_id " +
                    "WHERE a.account_id = :accountId " +
                    "AND a.isUsed = false " +
                    "AND p.isActive = true",
            nativeQuery = true
    )
    List<IAccountVoucher> getAccountVoucher(Long accountId);

    @Query("""
        SELECT ap FROM AccountPromotion ap
        JOIN FETCH ap.account
        WHERE ap.promotion.promotionId = :promotionId
    """)
    List<AccountPromotion> findByPromotion_PromotionId(@Param("promotionId") Long promotionId);

    @Modifying
    @Transactional
    @Query("DELETE FROM AccountPromotion ap WHERE ap.promotion.promotionId = :promotionId")
    void deleteByPromotionId(@Param("promotionId") Long promotionId);

}


