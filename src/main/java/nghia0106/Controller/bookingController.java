//package nghia0106.Controller;
//
//import nghia0106.Service.BookingService;
//import org.springframework.beans.factory.ObjectProvider;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RestController;
//
//import java.util.Map;
//import java.util.concurrent.ExecutorService;
//import java.util.concurrent.Executors;
//import java.util.concurrent.TimeUnit;
//import java.util.concurrent.atomic.AtomicInteger;
//
//@RestController
//@RequestMapping("/booking")
//public class bookingController {
//
//    @Autowired
//    private BookingService bookingService;
//
//    @GetMapping("/flashsaleSingletonAdvance")
//    public Map<String, Object> flashSale() throws InterruptedException {
//        bookingService.preloadStock(500L);
//
//        int totalRequest = 1000;
//        AtomicInteger success = new AtomicInteger(0);
//        AtomicInteger fail = new AtomicInteger(0);
//
//        ExecutorService executor = Executors.newFixedThreadPool(1000);
//
//        long start = System.currentTimeMillis();
//
//        for (int i = 0; i < totalRequest; i++) {
//            executor.submit(() -> {
//                if (bookingService.bookTicket(500L)) {
//                    success.incrementAndGet();
//                } else {
//                    fail.incrementAndGet();
//                }
//            });
//        }
//
//        executor.shutdown();
//        executor.awaitTermination(5, TimeUnit.MINUTES);
//
//        long time = System.currentTimeMillis() - start;
//
//        bookingService.syncDb(500L);
//
//        return Map.of(
//                "success", success.get(),
//                "fail", fail.get(),
//                "time_ms", time
//        );
//    }
//
//
//    @GetMapping("/flashsaleSingletonNormal")
//    public Map<String, Object> flashSale1() throws InterruptedException {
//
//        int totalRequest = 1000; // giả lập 1000 người mua
//        AtomicInteger success = new AtomicInteger(0);
//        AtomicInteger fail = new AtomicInteger(0);
//
//        ExecutorService executor = Executors.newFixedThreadPool(1000);
//        long start = System.currentTimeMillis();
//
//        for (int i = 0; i < totalRequest; i++) {
//            executor.submit(() -> {
//                if (bookingService.bookNormal(500L)) {
//                    success.incrementAndGet();
//                } else {
//                    fail.incrementAndGet();
//                }
////                        if (bookingService.book1()) {
////                    success.incrementAndGet();
////                } else {
////                    fail.incrementAndGet();
////                }
//            });
//        }
//        executor.shutdown();
//        executor.awaitTermination(1, TimeUnit.MINUTES);
//
//        long time = System.currentTimeMillis() - start;
//
//        return Map.of(
//                "success", success.get(),
//                "fail", fail.get(),
//                "time_ms", time
//        );
//    }
//
//    @Autowired
//    private ObjectProvider<BookingService> bookingServiceProvider;
//    @GetMapping("/flashsalePrototype")
//    public Map<String, Object> flashSalePr() throws InterruptedException {
//
//        int totalRequest = 10;
//        AtomicInteger success = new AtomicInteger(0);
//        AtomicInteger fail = new AtomicInteger(0);
//
//        ExecutorService executor = Executors.newFixedThreadPool(10);
//
//        long start = System.currentTimeMillis();
//
//        for (int i = 0; i < totalRequest; i++) {
//            executor.submit(() -> {
//                BookingService bookingService = bookingServiceProvider.getObject();
//
//                if (bookingService.bookAdvance(500L)) {
//                    success.incrementAndGet();
//                } else {
//                    fail.incrementAndGet();
//                }
////                if (bookingService.book1()) {
////                    success.incrementAndGet();
////                } else {
////                    fail.incrementAndGet();
////                }
//            });
//        }
//        executor.shutdown();
//        executor.awaitTermination(1, TimeUnit.MINUTES);
//
//        long time = System.currentTimeMillis() - start;
//
//        return Map.of(
//                "success", success.get(),
//                "fail", fail.get(),
//                "time_ms", time
//        );
//    }
//}
