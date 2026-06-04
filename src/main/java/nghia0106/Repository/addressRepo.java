package nghia0106.Repository;

import jakarta.transaction.Transactional;
import nghia0106.Entity.Address;
import nghia0106.Interface.IAddress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface addressRepo extends JpaRepository<Address,Long> {

    @Query(
            value="Select name as name,phone as phone,address as address,isDefault as isDefault from address where account_id=:accountId",nativeQuery = true
    )
    List<IAddress> getAddress(Long accountId);

    @Query("""
        SELECT a FROM Address a
        WHERE a.account.accountId = :accountId
        ORDER BY a.isDefault DESC, a.createdAt DESC
    """)
    List<Address> findAllByAccountId(@Param("accountId") Long accountId);

    @Query("""
        SELECT a FROM Address a
        WHERE a.account.accountId = :accountId AND a.isDefault = true
    """)
    Optional<Address> findDefaultByAccountId(@Param("accountId") Long accountId);

    @Modifying
    @Transactional
    @Query("UPDATE Address a SET a.isDefault = false WHERE a.account.accountId = :accountId")
    void clearAllDefault(@Param("accountId") Long accountId);

}
