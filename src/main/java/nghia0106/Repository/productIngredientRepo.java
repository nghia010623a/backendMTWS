package nghia0106.Repository;

import nghia0106.Entity.Address;
import nghia0106.Entity.ProductIngredient;
import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface productIngredientRepo extends JpaRepository<ProductIngredient,Long> {
    @Query("SELECT pi FROM ProductIngredient pi LEFT JOIN FETCH pi.ingredient WHERE pi.product.productId = :productId")
    java.util.List<ProductIngredient> findByProductIdWithIngredient(@Param("productId") Long productId);
}
