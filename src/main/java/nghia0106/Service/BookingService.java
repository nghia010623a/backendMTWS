//package nghia0106.Service;
//
//import jakarta.transaction.Transactional;
//import lombok.extern.slf4j.Slf4j;
//import nghia0106.Entity.Ticket;
//import nghia0106.Repository.ticketRepo;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.data.redis.core.StringRedisTemplate;
//import org.springframework.stereotype.Service;
//
//@Slf4j
//@Service
//public class BookingService{
//
//
//    @Autowired
//    private StringRedisTemplate redisTemplate;
//
//    @Autowired
//    private ticketRepo ticketRepo;
//
//
//    public void preloadStock(Long ticketId) {
//        Ticket ticket = ticketRepo.findById(500).orElseThrow();
//        redisTemplate.opsForValue().set("stock:", String.valueOf(ticket.getStock()));
//    }
//    public boolean bookTicket(Long ticketId) {
//        String key = "stock:";
//        Long stock = redisTemplate.opsForValue().decrement(key);
//        if (stock < 0) {
//            redisTemplate.opsForValue().increment(key);
//            return false;
//        }
//        return true;
//    }
//    @Transactional
//    public void syncDb(Long ticketId) {
//        String key = "stock:";
//        Long redisStock = Long.parseLong(redisTemplate.opsForValue().get(key));
//        Ticket ticket = ticketRepo.findById(500).orElseThrow();
//
//        int sold = ticket.getStock() - redisStock.intValue();
//        if(sold > 0) {
//            ticket.setStock(redisStock.intValue());
//            ticketRepo.save(ticket);
//        }
//    }
//    public void asyncDb()
//    {
//
//    }
//
//
//
//    @Transactional
//    public boolean bookAdvance(Long ticketId) {
//        Long stock = redisTemplate.opsForValue().decrement("stock");
//        if (stock < 0) {
//            redisTemplate.opsForValue().increment("stock");
//            return false;
//        }
//
//        int updated = ticketRepo.decreaseStock(500);
//        if (updated == 0) { // DB hết stock
//            redisTemplate.opsForValue().increment("stock");
//            return false;
//        }
//
//        return true;
//    }
//    @Transactional
//    public boolean bookNormal(Long id)
//    {
//          ticketRepo.decreaseStock(500);
//          return true;
//    }
//
//}