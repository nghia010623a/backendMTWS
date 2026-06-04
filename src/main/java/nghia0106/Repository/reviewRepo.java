package nghia0106.Repository;

import nghia0106.Entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface reviewRepo extends JpaRepository<Review,Long> {
    List<Review> findByIsActiveTrue();
    List<Review> findByIsActiveFalse();
    List<Review> findByProduct_ProductIdAndIsActiveTrueOrderByCreatedAtDesc(Long productId);
    List<Review> findByAccount_AccountId(Long accountId);
    List<Review> findByParentId(Long parentId);
    boolean existsByAccount_AccountIdAndProduct_ProductId(Long accountId, Long productId);

    @Query("""
        SELECT AVG(r.rating)
        FROM Review r
        WHERE r.product.productId = :productId
          AND r.isActive = true
    """)
    Double averageActiveRating(@Param("productId") Long productId);
}
