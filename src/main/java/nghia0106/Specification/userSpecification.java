//package nghia0106.Specification;
//
//import org.springframework.data.jpa.domain.Specification;
//
//public class userSpecification {
//    public static Specification<User> hasName(String name) {
//        return (root, query, cb) ->
//                cb.equal(root.get("ho"), name);
//                //.equal la =(gan doi tuong 1= doi tuong 2); root.get() return ve column trong db,
//                //.equal(obj1,obj2)
//                //return ten=nghia
//    }
//
//    public static Specification<User> ageGreaterThan(String gender) {
//        return (root, query, cb) ->
//                cb.equal(root.get("gender"), gender);
//    }
//}
