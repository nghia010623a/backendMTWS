//package nghia0106.Repository;
//
//import nghia0106.Entity.Ticket;
//import org.springframework.data.jpa.repository.JpaRepository;
//import org.springframework.data.jpa.repository.Modifying;
//import org.springframework.data.jpa.repository.Query;
//import org.springframework.data.repository.query.Param;
//import org.springframework.stereotype.Repository;
//
//@Repository
//public interface ticketRepo extends JpaRepository<Ticket,Integer> {
//    @Modifying
//    @Query("UPDATE Ticket t SET t.stock = t.stock - 1 WHERE t.id = :id AND t.stock > 0")
//    int decreaseStock(@Param("id") int id);
//
//}
