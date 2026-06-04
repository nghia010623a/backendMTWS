package nghia0106.Repository;

import nghia0106.Entity.Address;
import nghia0106.Entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface categoryRepo extends JpaRepository<Category,Long> {
    List<Category> findByIsActiveTrue();
    List<Category> findByIsActiveFalse();
}
