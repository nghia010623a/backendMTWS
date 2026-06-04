package nghia0106.Repository;

import nghia0106.Entity.Product;
import nghia0106.Interface.IProducts;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Map;

public interface productRepo extends JpaRepository<Product,Long> {
    @Query(
            value = """

                    SELECT\s
                                         p.product_id AS productId,
                                                                              p.category_id AS category,
                                                                              p.productName AS productName,
                                                                              p.price AS price,
                                                                              p.quantity AS quantity,
                                                                              p.rating AS rating,
                                                                              pi.imageUrl AS imageUrl
                                                                          FROM products p
                                                                          LEFT JOIN product_image pi
                                                                              ON p.product_id = pi.product_id
                                                                          WHERE pi.isMain = true
                """,
            nativeQuery = true
    )
    List<IProducts> getProducts();
    List<Product> findByProductNameContainingIgnoreCase(String name);

}
