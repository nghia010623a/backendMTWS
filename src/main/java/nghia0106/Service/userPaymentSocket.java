//package nghia0106.Service;
//
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.messaging.simp.SimpMessagingTemplate;
//import org.springframework.stereotype.Service;
//
//@Service
//public class userPaymentSocket {
//    @Autowired
//    private SimpMessagingTemplate messagingTemplate;
//    public void sendPaymentStatus( String status) {
//        messagingTemplate.convertAndSend(
//                "/noticeonly/payment",
//                status
//        );
//    }
//}
