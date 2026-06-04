package nghia0106.Repository;

import nghia0106.Entity.Address;
import nghia0106.Entity.ProductImage;
import org.springframework.data.jpa.repository.JpaRepository;

public interface productImageRepo extends JpaRepository<ProductImage,Long> {
    java.util.List<ProductImage> findByProduct_ProductId(Long productId);
}
