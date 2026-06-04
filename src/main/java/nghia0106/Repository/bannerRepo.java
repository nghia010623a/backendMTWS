package nghia0106.Repository;

import nghia0106.Entity.Address;
import nghia0106.Entity.Banner;
import org.springframework.data.jpa.repository.JpaRepository;

public interface bannerRepo extends JpaRepository<Banner,Long> {
}
