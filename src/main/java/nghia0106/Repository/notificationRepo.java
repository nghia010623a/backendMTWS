package nghia0106.Repository;

import nghia0106.Entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface notificationRepo extends JpaRepository<Notification,Long> {
    List<Notification> findAllByOrderByCreatedAtDesc();
    List<Notification> findByAccount_AccountIdOrderByCreatedAtDesc(Long accountId);
    Optional<Notification> findByNotificationIdAndAccount_AccountId(Long notificationId, Long accountId);
}
