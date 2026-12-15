package nghia0106.Service;

import jakarta.transaction.Transactional;
import nghia0106.DTO.DtoRequest;
import nghia0106.DTO.DtoResponse;
import nghia0106.DTO.DTOLayers;
import nghia0106.Entity.*;
import nghia0106.Repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

@Service
public class OrderService {
    // Request DTO — nhận từ frontend
    @Autowired
    OrderRepository orderRepo;
    @Autowired
    OrderDetailRepository detailRepo;
    @Autowired
    paymentRepo paymentRepo;
    @Autowired
    orderStatusHistoryRepo historyRepo;
    @Autowired
    promotionRepo       promoRepo;
    @Autowired
    AccountPromotionRepository accPromoRepo;
    @Autowired
    addressRepo         addressRepo;
    @Autowired
    productRepo     productRepo;
    @Autowired
    accountRepo     accountRepo;
    @Autowired
    reviewRepo reviewRepo;
    @Autowired
    notificationRepo notificationRepo;
    @Autowired
    SimpMessagingTemplate messagingTemplate;
    @Autowired
    userMailservice mailService;

    private int calculateEarnedPoints(BigDecimal amount) {
        if (amount == null) return 0;
        return Math.max(0, amount.intValue() / 100);
    }

    private Size resolveSize(String size) {
        if (size == null || size.isBlank()) {
            return Size.M;
        }
        try {
            return Size.valueOf(size.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            return Size.M;
        }
    }

    private String joinToppings(List<String> toppings) {
        if (toppings == null || toppings.isEmpty()) return null;
        List<String> cleaned = toppings.stream()
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(s -> !s.isBlank())
                .distinct()
                .toList();
        return cleaned.isEmpty() ? null : String.join(", ", cleaned);
    }

    private String sanitizeText(String value) {
        if (value == null) return null;
        String cleaned = value.replace(';', ',').trim();
        return cleaned.isEmpty() ? null : cleaned;
    }

    private void notifyAdminNewOrder(Order order) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("type", "NEW_ORDER");
        payload.put("title", "Đơn hàng mới #" + order.getOrderId());
        payload.put("content", "Khách " + (order.getAccount() != null ? order.getAccount().getUsername() : "N/A")
                + " vừa đặt đơn " + (order.getAmount() != null ? order.getAmount().intValue() : 0) + "đ.");
        payload.put("orderId", order.getOrderId());
        payload.put("account", order.getAccount() != null ? order.getAccount().getUsername() : "N/A");
        payload.put("amount", order.getAmount() != null ? order.getAmount().doubleValue() : 0.0);
        payload.put("status", order.getStatus());
        payload.put("createdAt", LocalDateTime.now().toString());
        messagingTemplate.convertAndSend("/noticeall/admin/orders", payload);
    }

    private void sendOrderCreatedEmail(Order order, List<OrderDetail> details) {
        if (order.getAccount() == null || order.getAccount().getEmail() == null || order.getAccount().getEmail().isBlank()) {
            return;
        }
        String subject = "BingChun - Xác nhận đơn hàng #" + order.getOrderId();
        String rows = details.stream().map(d -> {
            String topping = d.getToppings() != null && !d.getToppings().isBlank() ? d.getToppings() : "Không";
            String note = d.getNote() != null && !d.getNote().isBlank() ? d.getNote() : "Không";
            return """
                    <tr>
                      <td style="padding:12px 14px;border-bottom:1px solid #edf2f7;">
                        <div style="font-weight:700;color:#0f172a">%s</div>
                        <div style="font-size:12px;color:#64748b">Size %s • Topping: %s • Ghi chú: %s</div>
                      </td>
                      <td style="padding:12px 14px;border-bottom:1px solid #edf2f7;text-align:center;font-weight:700;color:#0f172a">%d</td>
                      <td style="padding:12px 14px;border-bottom:1px solid #edf2f7;text-align:right;font-weight:800;color:#006977">%sđ</td>
                    </tr>
                    """.formatted(
                    d.getProduct() != null ? d.getProduct().getProductName() : "Sản phẩm",
                    d.getSize() != null ? d.getSize().name() : "M",
                    topping,
                    note,
                    d.getQuantity() != null ? d.getQuantity() : 0,
                    d.getPrice() != null ? String.format("%,d", d.getPrice().intValue()) : "0"
            );
        }).reduce("", String::concat);

        String content = """
                <div style="margin:0;background:#f4f8fb;padding:24px 0;font-family:Arial,Helvetica,sans-serif;color:#0f172a">
                  <div style="max-width:720px;margin:0 auto;background:#ffffff;border-radius:24px;overflow:hidden;box-shadow:0 18px 50px rgba(15,23,42,.12)">
                    <div style="padding:28px 32px;background:linear-gradient(135deg,#006977,#38bdf8);color:#fff">
                      <div style="font-size:12px;letter-spacing:.18em;text-transform:uppercase;font-weight:700;opacity:.85">BingChun</div>
                      <h2 style="margin:10px 0 0;font-size:28px;line-height:1.2">Đơn hàng #%d đã được ghi nhận</h2>
                      <p style="margin:10px 0 0;font-size:15px;line-height:1.7;opacity:.95">Xin chào %s, chúng tôi đã tiếp nhận đơn hàng của bạn và đang xử lý ngay.</p>
                    </div>
                    <div style="padding:28px 32px">
                      <div style="display:grid;grid-template-columns:repeat(3,1fr);gap:12px;margin-bottom:20px">
                        <div style="background:#f8fafc;border:1px solid #e2e8f0;border-radius:18px;padding:14px 16px">
                          <div style="font-size:12px;color:#64748b;font-weight:700;text-transform:uppercase;letter-spacing:.08em">Trạng thái</div>
                          <div style="margin-top:6px;font-size:16px;font-weight:800;color:#0f172a">%s</div>
                        </div>
                        <div style="background:#f8fafc;border:1px solid #e2e8f0;border-radius:18px;padding:14px 16px">
                          <div style="font-size:12px;color:#64748b;font-weight:700;text-transform:uppercase;letter-spacing:.08em">Tổng tiền</div>
                          <div style="margin-top:6px;font-size:16px;font-weight:800;color:#006977">%,dđ</div>
                        </div>
                        <div style="background:#f8fafc;border:1px solid #e2e8f0;border-radius:18px;padding:14px 16px">
                          <div style="font-size:12px;color:#64748b;font-weight:700;text-transform:uppercase;letter-spacing:.08em">Thời gian</div>
                          <div style="margin-top:6px;font-size:16px;font-weight:800;color:#0f172a">%s</div>
                        </div>
                      </div>
                      <div style="font-size:18px;font-weight:800;margin:0 0 12px;color:#0f172a">Chi tiết đơn hàng</div>
                      <table style="width:100%%;border-collapse:collapse;border:1px solid #e2e8f0;border-radius:18px;overflow:hidden">
                        <thead>
                          <tr style="background:#f8fafc">
                            <th style="text-align:left;padding:12px 14px;font-size:12px;text-transform:uppercase;letter-spacing:.08em;color:#64748b">Sản phẩm</th>
                            <th style="text-align:center;padding:12px 14px;font-size:12px;text-transform:uppercase;letter-spacing:.08em;color:#64748b">SL</th>
                            <th style="text-align:right;padding:12px 14px;font-size:12px;text-transform:uppercase;letter-spacing:.08em;color:#64748b">Giá</th>
                          </tr>
                        </thead>
                        <tbody>
                          %s
                        </tbody>
                      </table>
                      <div style="margin-top:24px;font-size:14px;color:#475569;line-height:1.8">
                        Cảm ơn bạn đã chọn BingChun. Nếu có thắc mắc, vui lòng phản hồi email này hoặc liên hệ bộ phận chăm sóc khách hàng.
                      </div>
                    </div>
                  </div>
                </div>
                """.formatted(
                order.getOrderId(),
                order.getAccount().getUsername(),
                order.getStatus(),
                order.getAmount() != null ? order.getAmount().intValue() : 0,
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")),
                rows
        );
        ResponseEntity<?> mailResult = mailService.sendHtmlMail(order.getAccount().getEmail(), subject, content);
        if (mailResult == null || !mailResult.getStatusCode().is2xxSuccessful()) {
            System.err.println(">>> Mail xác nhận đơn hàng thất bại cho orderId=" + order.getOrderId());
        }
    }

    private void consumeProductStock(List<DTOLayers.CreateOrderRequest.OrderItemDTO> items) {
        if (items == null || items.isEmpty()) return;
        Map<Long, Integer> required = new HashMap<>();
        for (DTOLayers.CreateOrderRequest.OrderItemDTO item : items) {
            if (item == null || item.getProductId() == null) continue;
            int qty = Math.max(1, item.getQuantity() != null ? item.getQuantity() : 1);
            required.merge(item.getProductId(), qty, Integer::sum);
        }

        for (Map.Entry<Long, Integer> entry : required.entrySet()) {
            Product product = productRepo.findById(entry.getKey())
                    .orElseThrow(() -> new RuntimeException("Sản phẩm không tồn tại: " + entry.getKey()));
            int available = product.getQuantity() != null ? product.getQuantity() : 0;
            if (available < entry.getValue()) {
                throw new RuntimeException("Sản phẩm " + product.getProductName() + " không đủ số lượng");
            }
        }

        for (Map.Entry<Long, Integer> entry : required.entrySet()) {
            Product product = productRepo.findById(entry.getKey()).orElseThrow();
            int available = product.getQuantity() != null ? product.getQuantity() : 0;
            product.setQuantity(available - entry.getValue());
            productRepo.save(product);
        }
    }

    // ── TẠO ĐƠN HÀNG (COD hoặc chờ webhook bank) ──
    @Transactional
    public DTOLayers.CreateOrderResponse createOrder(DTOLayers.CreateOrderRequest req, Long accountId) {
        System.out.println(">>> Đang thực hiện đặt đơn cho accountId nhận được là: " + accountId);
        Account account = accountRepo.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Tài khoản không tồn tại"));

        // 1. Xử lý địa chỉ
        Address deliveryAddress = null;
        if ("ship".equals(req.getDeliveryMode()) && req.getAddress() != null) {
            // Tìm địa chỉ khớp trong DB, hoặc tạo mới tạm
            deliveryAddress = addressRepo.findAllByAccountId(accountId).stream()
                    .filter(a -> a.getPhone().equals(req.getAddress().getPhone()))
                    .findFirst()
                    .orElseGet(() -> {
                        Address newAddr = new Address();
                        newAddr.setAccount(account);
                        newAddr.setName(sanitizeText(req.getAddress().getName()));
                        newAddr.setPhone(sanitizeText(req.getAddress().getPhone()));
                        newAddr.setAddress(sanitizeText(req.getAddress().getAddress()));
                        newAddr.setCreatedAt(LocalDateTime.now());
                        newAddr.setIsDefault(false);
                        return addressRepo.save(newAddr);
                    });
        }

        // 2. Xử lý voucher
        Promotion promotion = null;
        if (req.getVoucherCode() != null && !req.getVoucherCode().isBlank()) {
            promotion = promoRepo.findEligibleByCodeForAccount(accountId, req.getVoucherCode())
                    .orElseThrow(() -> new RuntimeException("Voucher không hợp lệ hoặc đã được dùng"));

            int orderSubtotal = req.getSubtotal() != null ? req.getSubtotal() : req.getTotal();
            int minOrderAmount = promotion.getMinOrderAmount() != null ? promotion.getMinOrderAmount() : 0;
            if (orderSubtotal < minOrderAmount) {
                throw new RuntimeException("Đơn hàng chưa đạt mức tối thiểu để áp dụng voucher");
            }

            if (!Boolean.TRUE.equals(promotion.getApplyToAll())) {
                AccountPromotion accPromo = accPromoRepo
                        .findUnusedByAccountAndCode(accountId, req.getVoucherCode())
                        .orElseThrow(() -> new RuntimeException("Voucher không hợp lệ hoặc đã được dùng"));
                accPromoRepo.markAsUsed(accountId, req.getVoucherCode(), LocalDateTime.now());
            }

            // Đánh dấu đã dùng + giảm quantity
            int updated = promoRepo.decrementQuantity(promotion.getPromotionId());
            if (updated == 0) throw new RuntimeException("Voucher đã hết lượt dùng");
        }

        int pointsUsed = req.getPointsUsed() != null ? req.getPointsUsed() : 0;
        if (pointsUsed < 0) {
            throw new RuntimeException("Điểm đổi không hợp lệ");
        }
        int currentPoint = account.getPoint() != null ? account.getPoint() : 0;
        if (pointsUsed > currentPoint) {
            throw new RuntimeException("Bạn không đủ điểm để đổi");
        }

        // 3. Tạo đơn hàng
        Order order = new Order();
        order.setAccount(account);
        order.setAddress(deliveryAddress);
        order.setPromotion(promotion);
        order.setOrderDate(LocalDateTime.now());
        boolean isDelivery = "ship".equals(req.getDeliveryMode());

        order.setOrderMethod(
                isDelivery
                        ? Order.OrderMethod.delivery
                        : Order.OrderMethod.takeaway
        );
        order.setAmount(BigDecimal.valueOf(req.getTotal()));
        int earnedPoints = calculateEarnedPoints(order.getAmount());

        // COD → PENDING, Bank → WAITING_PAYMENT
        String initStatus = "cod".equals(req.getPaymentMethod()) ? "PENDING" : "WAITING_PAYMENT";
        order.setStatus(initStatus);

        Order savedOrder = orderRepo.saveAndFlush(order);

        // 4. Tạo order details
        List<OrderDetail> details = req.getItems().stream().map(item -> {
            Product product = productRepo.findById(item.getProductId())
                    .orElseThrow(() -> new RuntimeException("Sản phẩm không tồn tại: " + item.getProductId()));

            OrderDetail od = new OrderDetail();
            od.setOrder(savedOrder);
            od.setProduct(product);
            od.setQuantity(item.getQuantity());
            od.setPrice(BigDecimal.valueOf(item.getPrice()));
            od.setSize(resolveSize(item.getSize()));
            od.setNote(sanitizeText(item.getNote()));
            od.setToppings(joinToppings(item.getToppings()));
            return od;
        }).toList();

        detailRepo.saveAll(details);

        if ("cod".equals(req.getPaymentMethod())) {
            consumeProductStock(req.getItems());
        }

        // 5. Tạo bản ghi payment
        Payment payment = new Payment();
        payment.setOrder(savedOrder);
        payment.setPaymentMethod("cod".equals(req.getPaymentMethod()) ? "COD" : "BANK_TRANSFER");
        payment.setPaymentStatus("cod".equals(req.getPaymentMethod()) ? "PENDING" : "WAITING");
        payment.setPaymentDate(LocalDateTime.now());
        paymentRepo.save(payment);

        // 6. Ghi lịch sử trạng thái
        OrderStatusHistory history = new OrderStatusHistory();
        history.setOrder(savedOrder);
        history.setStatus(initStatus);
        history.setChangedBy(account);
        history.setChangedAt(LocalDateTime.now());
        historyRepo.save(history);

        try {
            account.setPoint(currentPoint - pointsUsed);
            if ("cod".equals(req.getPaymentMethod())) {
                account.setPoint(account.getPoint() + earnedPoints);
            }
            accountRepo.save(account);
        } catch (Exception ex) {
            System.err.println(">>> Không cập nhật được điểm cho accountId=" + accountId + ": " + ex.getMessage());
        }

        try {
            notifyAdminNewOrder(savedOrder);
        } catch (Exception ex) {
            System.err.println(">>> Không gửi được thông báo admin cho đơn " + savedOrder.getOrderId() + ": " + ex.getMessage());
        }

        try {
            sendOrderCreatedEmail(savedOrder, details);
        } catch (Exception ex) {
            System.err.println(">>> Không gửi được email xác nhận đơn " + savedOrder.getOrderId() + ": " + ex.getMessage());
        }

        return DTOLayers.CreateOrderResponse.builder()
                .orderCode(savedOrder.getOrderId())
                .status(initStatus)
                .paymentMethod(req.getPaymentMethod())
                .message("Đặt hàng thành công")
                .pointsUsed(pointsUsed)
                .earnedPoints("cod".equals(req.getPaymentMethod()) ? earnedPoints : 0)
                .currentPoint(account.getPoint())
                .build();
    }

    // ── XÁC NHẬN THANH TOÁN (Gọi từ PayOS Webhook) ──
    @Transactional
    public void confirmPayment(Long orderCode) {
        // orderCode từ PayOS = orderId trong DB
        Order order = orderRepo.findById(orderCode)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đơn: " + orderCode));

        Payment payment = paymentRepo.findByOrderId(orderCode).orElse(null);
        if (payment != null && "PAID".equals(payment.getPaymentStatus())) return; // idempotent

        // Cập nhật trạng thái đơn
        orderRepo.updateStatus(orderCode, "CONFIRMED");

        // Cập nhật payment
        paymentRepo.updatePaymentStatus(
                orderCode,
                "PAID",
                (int)(orderCode % Integer.MAX_VALUE), // transactionId tạm
                LocalDateTime.now()
        );

        // Ghi lịch sử
        OrderStatusHistory history = new OrderStatusHistory();
        history.setOrder(order);
        history.setStatus("CONFIRMED");
        history.setChangedAt(LocalDateTime.now());
        historyRepo.save(history);

        List<OrderDetail> paidDetails = detailRepo.findByOrderId(orderCode);
        List<DTOLayers.CreateOrderRequest.OrderItemDTO> paidItems = new ArrayList<>();
        for (OrderDetail detail : paidDetails) {
            DTOLayers.CreateOrderRequest.OrderItemDTO item = new DTOLayers.CreateOrderRequest.OrderItemDTO();
            item.setProductId(detail.getProduct() != null ? detail.getProduct().getProductId() : null);
            item.setQuantity(detail.getQuantity());
            paidItems.add(item);
        }
        consumeProductStock(paidItems);

        if (order.getAccount() != null) {
            Account account = order.getAccount();
            int currentPoint = account.getPoint() != null ? account.getPoint() : 0;
            account.setPoint(currentPoint + calculateEarnedPoints(order.getAmount()));
            accountRepo.save(account);
        }

        Map<String, Object> payload = new HashMap<>();
        payload.put("type", "PAYMENT_CONFIRMED");
        payload.put("title", "Đơn hàng #" + order.getOrderId() + " đã thanh toán");
        payload.put("content", "Đơn hàng của " + (order.getAccount() != null ? order.getAccount().getUsername() : "N/A")
                + " đã được xác nhận thanh toán.");
        payload.put("orderId", order.getOrderId());
        payload.put("account", order.getAccount() != null ? order.getAccount().getUsername() : "N/A");
        payload.put("amount", order.getAmount() != null ? order.getAmount().doubleValue() : 0.0);
        payload.put("status", order.getStatus());
        payload.put("createdAt", LocalDateTime.now().toString());
        messagingTemplate.convertAndSend("/noticeall/admin/orders", payload);
    }

    // ── LẤY DANH SÁCH ĐƠN HÀNG CỦA USER ──
    @Transactional
    public List<Order> getOrdersByAccount(Long accountId) {
        return orderRepo.findAllByAccountIdWithDetails(accountId);
    }

    // ── LẤY CHI TIẾT 1 ĐƠN ──
    @Transactional
    public Order getOrderDetail(Long orderId, Long accountId) {
        Order order = orderRepo.findByIdWithDetails(orderId)
                .orElseThrow(() -> new RuntimeException("Đơn hàng không tồn tại"));

        if (!order.getAccount().getAccountId().equals(accountId)) {
            throw new RuntimeException("Không có quyền xem đơn này");
        }
        return order;
    }

    @Transactional
    public DtoResponse.ReviewResponse createReview(Long orderId, Long accountId, DtoRequest.CreateReviewRequest req) {
        if (req.productId() == null) {
            throw new RuntimeException("Thiếu sản phẩm cần đánh giá");
        }
        if (req.rating() == null || req.rating() < 1 || req.rating() > 5) {
            throw new RuntimeException("Rating phải từ 1 đến 5");
        }

        Order order = getOrderDetail(orderId, accountId);
        String status = order.getStatus() == null ? "" : order.getStatus().toLowerCase(Locale.ROOT);
        if (!status.equals("delivered") && !status.equals("completed")) {
            throw new RuntimeException("Chỉ được đánh giá sau khi đơn hàng hoàn thành");
        }

        boolean productInOrder = order.getOrderDetails() != null && order.getOrderDetails().stream()
                .anyMatch(detail -> detail.getProduct() != null
                        && detail.getProduct().getProductId().equals(req.productId()));
        if (!productInOrder) {
            throw new RuntimeException("Sản phẩm không thuộc đơn hàng này");
        }

        if (reviewRepo.existsByAccount_AccountIdAndProduct_ProductId(accountId, req.productId())) {
            throw new RuntimeException("Bạn đã đánh giá sản phẩm này");
        }

        Account account = accountRepo.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Tài khoản không tồn tại"));
        Product product = productRepo.findById(req.productId())
                .orElseThrow(() -> new RuntimeException("Sản phẩm không tồn tại"));

        Review review = new Review();
        review.setAccount(account);
        review.setProduct(product);
        review.setRating(req.rating());
        review.setContent(req.content() == null ? "" : req.content().trim());
        review.setCreatedAt(LocalDateTime.now());
        review.setIsActive(true);
        review = reviewRepo.save(review);

        Double avg = reviewRepo.averageActiveRating(product.getProductId());
        product.setRating(avg == null ? 0 : (int) Math.round(avg));
        productRepo.save(product);

        return new DtoResponse.ReviewResponse(
                review.getReviewId(),
                product.getProductName(),
                account.getUsername(),
                review.getRating(),
                review.getContent(),
                review.getIsActive());
    }

    @Transactional
    public List<Long> getMyReviewedProductIds(Long accountId) {
        return reviewRepo.findByAccount_AccountId(accountId).stream()
                .filter(r -> r.getParentId() == null)
                .filter(r -> r.getProduct() != null)
                .map(r -> r.getProduct().getProductId())
                .distinct()
                .toList();
    }

    @Transactional
    public List<Map<String, Object>> getProductReviews(Long productId) {
        List<Review> reviews = reviewRepo.findByProduct_ProductIdAndIsActiveTrueOrderByCreatedAtDesc(productId);
        return reviews.stream()
                .filter(r -> r.getParentId() == null)
                .map(r -> reviewToMap(r, reviews.stream()
                        .filter(reply -> r.getReviewId().equals(reply.getParentId()))
                        .map(reply -> reviewToMap(reply, List.of()))
                        .toList()))
                .toList();
    }

    @Transactional
    public List<Map<String, Object>> getNotifications(Long accountId) {
        return notificationRepo.findByAccount_AccountIdOrderByCreatedAtDesc(accountId).stream()
                .map(this::notificationToMap)
                .toList();
    }

    @Transactional
    public Map<String, Object> markNotificationAsRead(Long notificationId, Long accountId) {
        Notification notification = notificationRepo.findByNotificationIdAndAccount_AccountId(notificationId, accountId)
                .orElseThrow(() -> new RuntimeException("Thông báo không tồn tại"));
        notification.setIsRead(true);
        return notificationToMap(notificationRepo.save(notification));
    }

    @Transactional
    public Map<String, Object> syncOrderEmail(Long orderId, Long accountId, String action) {
        Order order = orderRepo.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Đơn hàng không tồn tại"));
        if (order.getAccount() == null || !Objects.equals(order.getAccount().getAccountId(), accountId)) {
            throw new RuntimeException("Không có quyền thao tác với đơn này");
        }
        Map<String, Object> response = new HashMap<>();
        response.put("orderId", orderId);
        response.put("action", action == null ? "" : action);
        response.put("message", "Email sync accepted");
        return response;
    }

    private Map<String, Object> notificationToMap(Notification n) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", n.getNotificationId());
        map.put("title", n.getTitle());
        map.put("content", n.getContent());
        map.put("createdAt", n.getCreatedAt() != null ? n.getCreatedAt().toString() : "");
        map.put("read", Boolean.TRUE.equals(n.getIsRead()));
        return map;
    }

    private Map<String, Object> reviewToMap(Review r, List<Map<String, Object>> replies) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", r.getReviewId());
        map.put("productId", r.getProduct() != null ? r.getProduct().getProductId() : null);
        map.put("productName", r.getProduct() != null ? r.getProduct().getProductName() : "");
        map.put("username", r.getAccount() != null ? r.getAccount().getUsername() : "Người dùng");
        map.put("rating", r.getRating());
        map.put("content", r.getContent());
        map.put("createdAt", r.getCreatedAt() != null ? r.getCreatedAt().toString() : "");
        map.put("parentId", r.getParentId());
        map.put("replies", replies);
        return map;
    }
}
