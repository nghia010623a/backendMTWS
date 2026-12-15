package nghia0106.Repository;

import nghia0106.Entity.Address;
import nghia0106.Entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface roleRepo extends JpaRepository<Role,Long> {
    Optional<Role> findByRoleName(String roleName);
    Optional<Role> findByRoleNameIgnoreCase(String roleName);

}
