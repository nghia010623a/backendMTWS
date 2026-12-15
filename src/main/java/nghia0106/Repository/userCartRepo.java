package nghia0106.Repository;

import jakarta.transaction.Transactional;
import nghia0106.Entity.Address;
import nghia0106.Entity.UserCart;
import nghia0106.Interface.IProducts;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Map;

public interface userCartRepo extends JpaRepository<UserCart,Long> {
    @Modifying
    @Transactional
    @Query(
            value = "INSERT INTO user_cart(account_id) VALUES (:accountId)",
            nativeQuery = true
    )
    void insertCart(Long accountId);

    @Query(
            value = "SELECT cart_id FROM user_cart WHERE account_id = :accountId",
            nativeQuery = true
    )
    Long findCartId(Long accountId);

    @Modifying
    @Transactional
    @Query(
            value = "INSERT INTO detailCart(cart_id, product_id, quantity)\n" +
                    "values(:cartId,:productId,:quantity)\n" +
                    "ON DUPLICATE KEY UPDATE\n" +
                    "quantity = quantity + VALUES(quantity); ",
            nativeQuery = true
    )
    void insertDetailCart(Long productId,Long cartId,Integer quantity);

    @Modifying
    @Transactional
    @Query(
            value = "INSERT INTO detailCart(cart_id, product_id, quantity)\n" +
                    "values(:cartId,:productId,:quantity)\n" +
                    "ON DUPLICATE KEY UPDATE\n" +
                    "quantity = VALUES(quantity); ",
            nativeQuery = true
    )
    void setDetailCartQuantity(Long productId, Long cartId, Integer quantity);


    @Query(
            value = "SELECT COALESCE(SUM(quantity),0) FROM detailCart WHERE cart_id = :cartId",
            nativeQuery = true
    )
    Integer getCart(Long cartId);

    @Query(
            value = "SELECT \n" +
                    "    p.product_id as productId," +
                    "    MAX(p.productName) AS productName,\n" +
                    "    MAX(p.price) AS price,\n" +
                    "    MAX(i.imageUrl) AS imageUrl,\n" +
                    "    SUM(d.quantity) AS quantity\n" +
                    "FROM user_cart u\n" +
                    "INNER JOIN detailCart d\n" +
                    "    ON u.cart_id = d.cart_id\n" +
                    "INNER JOIN products p\n" +
                    "    ON d.product_id = p.product_id\n" +
                    "INNER JOIN product_image i\n" +
                    "    ON p.product_id = i.product_id\n" +
                    "WHERE i.isMain = 1\n" +
                    "AND u.account_id = :accountId\n" +
                    "GROUP BY p.product_id;\n",
            nativeQuery = true
    )
    List<IProducts> getdataCart(Long accountId);

//    @Modifying
//    @Transactional
//    @Query(
//            value = "INSERT INTO detailCart(product_id,cart_id,quantity) values(:productId,:cartId,:quantity)",
//            nativeQuery = true
//    )
//    void updateCart(Long productId,Long cartId,Integer quantity);
@Modifying
@Transactional
@Query(value = """
    DELETE FROM detailCart 
    WHERE cart_id = :cartId 
    AND product_id = :productId
""", nativeQuery = true)
void deleteInCart(Long productId,Long cartId);


}
