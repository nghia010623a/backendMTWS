//package nghia0106.Repository;
//
//import nghia0106.Entity.Food;
//import org.springframework.data.jpa.repository.JpaRepository;
//import org.springframework.data.jpa.repository.Query;
//
//import java.util.List;
//
//public interface userFood extends JpaRepository<Food,Integer> {
//    @Query
//            (
//                    value="select * from food",
//                    nativeQuery = true
//            )
//    List<Food> findFood();
//}
