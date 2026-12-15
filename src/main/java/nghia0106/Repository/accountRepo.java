package nghia0106.Repository;

import jakarta.transaction.Transactional;
import nghia0106.Entity.Account;
import nghia0106.Interface.IAccountCheck;
import nghia0106.Interface.IAccountDTO;
import nghia0106.Interface.IDetailAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface accountRepo extends JpaRepository<Account,Long> {
    @Query(
            value = "select password,image,email,username,            account_id AS accountId ,isUpdateProfile AS isUpdateProfile from accounts where (username=:indentity or email=:indentity)\n" +
                    "and isActive=true;\n" +
                    "\n",
            nativeQuery = true
    )
    IAccountDTO checkLogin(String indentity);
    List<Account> findByIsActiveTrue();      // isActive = true
    List<Account> findByIsActiveFalse();
    List<Account> findByRole_RoleNameIgnoreCase(String roleName);
    Optional<Account> findByUsername(String username);
    Optional<Account> findByEmail(String email);
    @Query(
            value = "select count(*) from accounts where username=:username",
            nativeQuery = true
    )
    int checkAdminExist(String username);
    @Query(
            value = "select role_name from accounts inner join roles on accounts.role_id=roles.role_id where username=:identity or email=:identity",
            nativeQuery = true
    )
    String checkRole(String identity);
    @Query(
            value = """
                    SELECT 
    EXISTS(SELECT 1 FROM accounts WHERE username = :username) AS usernameExists,
    EXISTS(SELECT 1 FROM accounts WHERE email = :email) AS emailExists
""",
            nativeQuery = true
    )
    Map<String, Object> checkExist(String username, String email);

    @Modifying
    @Transactional
    @Query(
            value = "UPDATE accounts SET isUpdateProfile=1 WHERE username = :username or email=:username",
            nativeQuery = true
    )
    int updateAccount(
            @Param("username") String username
    );
    @Query(
            value = """
                    SELECT a.username, a.email, a.point, a.image, addr.phone AS phonenum, r.role_name AS role
                    FROM accounts a
                    LEFT JOIN roles r ON r.role_id = a.role_id
                    LEFT JOIN address addr ON addr.account_id = a.account_id AND addr.isDefault = true
                    WHERE a.username = :username OR a.email = :username
                    LIMIT 1
                    """,
            nativeQuery = true
    )
    IDetailAccount detailAccount(@Param("username") String username);

    @Query(
            value = "SELECT account_id, isUpdateProfile FROM accounts WHERE email = :email",
            nativeQuery = true
    )
    IAccountCheck checkExistAccount(String email);

    @Modifying
    @Transactional
    @Query(
            value = "Insert into address (account_id,name,phone,address,createdAt,isDefault) values(:accountId,:name,:phone,:address, NOW(),:isDefault)",
            nativeQuery = true
    )
    void updateAddress(Long accountId,String name,String phone,String address,int isDefault);


}
