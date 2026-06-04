package nghia0106.Service;

import nghia0106.Entity.Account;
import nghia0106.Entity.AuditLog;
import nghia0106.Repository.accountRepo;
import nghia0106.Repository.auditLogRepo;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class AuditLogService {

    private final auditLogRepo auditLogRepo;
    private final accountRepo accountRepo;

    public AuditLogService(auditLogRepo auditLogRepo, accountRepo accountRepo) {
        this.auditLogRepo = auditLogRepo;
        this.accountRepo = accountRepo;
    }

    public void log(String action) {
        String username = "system";
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated()
                && auth.getPrincipal() != null
                && !"anonymousUser".equals(auth.getPrincipal())) {
            username = auth.getName();
        }

        Account account = accountRepo.findByUsername(username).orElse(null);

        AuditLog entry = new AuditLog();
        entry.setAccount(account);
        entry.setAction(action);
        entry.setCreatedAt(LocalDateTime.now());
        auditLogRepo.save(entry);
    }
}
