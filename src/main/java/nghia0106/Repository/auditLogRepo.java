package nghia0106.Repository;

import nghia0106.Entity.Address;
import nghia0106.Entity.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface auditLogRepo extends JpaRepository<AuditLog,Long> {
    java.util.List<AuditLog> findAllByOrderByCreatedAtDesc();
}
