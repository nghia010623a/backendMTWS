//package nghia0106.Repository;
//import java.util.List;
//
//import org.springframework.data.jpa.repository.JpaRepository;
//import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
//import org.springframework.data.jpa.repository.Modifying;
//import org.springframework.data.jpa.repository.Query;
//
//import jakarta.transaction.Transactional;
//
//public interface repouser extends JpaRepository<User,Integer>,JpaSpecificationExecutor<User>{
//    @Query(
//        value = "select * from usernghia1 where tuoi = :tuoi",
//        nativeQuery = true
//    )
//    List<User> findbyAge(Integer tuoi);
//
//
//
//
//
//    @Modifying
//    @Query(value="update usernghia1 set gender='MALE' where phonenum='0921775711'",nativeQuery=true)
//    @Transactional
//    Integer updategender();
//
//}