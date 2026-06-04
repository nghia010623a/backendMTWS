package nghia0106.Repository;

import nghia0106.Entity.Address;
import nghia0106.Entity.Ingredient;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ingredientRepo extends JpaRepository<Ingredient,Long> {
}
