package nghia0106.Repository;

import nghia0106.Entity.Contact;
import org.springframework.data.jpa.repository.JpaRepository;

public interface contactRepo extends JpaRepository<Contact,Long> {
}
