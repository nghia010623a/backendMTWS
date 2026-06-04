//package nghia0106.Repository;
//
//import org.springframework.data.jpa.repository.JpaRepository;
//import org.springframework.data.jpa.repository.Query;
//
//public interface  UserRepo2 extends JpaRepository<User2,Integer>{
//    @Query(
//        value = "select password from dbofnghia where name=:name",
//        nativeQuery = true
//    )
//    String checkLogin(String name);
//
//    @Query(
//        value = "select count(*) from dbofnghia where name=:name",
//        nativeQuery = true
//    )
//    int checkAdminExist(String name);
//    @Query(
//        value = "select roles from dbofnghia where name=:name",
//        nativeQuery = true
//    )
//    String checkRole(String name);
//
//}
