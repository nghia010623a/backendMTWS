package nghia0106.Controller;

import jakarta.servlet.http.HttpServletRequest;
import nghia0106.DTO.DtoRequest;
import nghia0106.DTO.DtoResponse;
import lombok.RequiredArgsConstructor;
import nghia0106.DTO.DTOLayers;
import nghia0106.Entity.Order;
import nghia0106.Service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/orders")
    public ResponseEntity<DTOLayers.CreateOrderResponse> createOrder(@RequestBody DTOLayers.CreateOrderRequest req, @AuthenticationPrincipal Jwt jwt) {

        Long accountId = Long.parseLong(jwt.getClaim("accountId").toString());
        DTOLayers.CreateOrderResponse res = orderService.createOrder(req, accountId);
        return ResponseEntity.ok(res);
    }

    @GetMapping("/orders")
    public ResponseEntity<List<Order>> getMyOrders(@AuthenticationPrincipal Jwt jwt) {
        Long accountId = Long.parseLong(jwt.getClaim("accountId").toString());
        return ResponseEntity.ok(orderService.getOrdersByAccount(accountId));
    }

    @GetMapping("/orders/{orderId}")
    public ResponseEntity<Order> getOrderDetail(
            @PathVariable Long orderId,
            @AuthenticationPrincipal Jwt jwt) {

        Long accountId = Long.parseLong(jwt.getClaim("accountId").toString());
        return ResponseEntity.ok(orderService.getOrderDetail(orderId, accountId));
    }

    @PostMapping("/orders/{orderId}/reviews")
    public ResponseEntity<DtoResponse.ReviewResponse> createReview(
            @PathVariable Long orderId,
            @RequestBody DtoRequest.CreateReviewRequest req,
            @AuthenticationPrincipal Jwt jwt) {
        Long accountId = Long.parseLong(jwt.getClaim("accountId").toString());
        return ResponseEntity.ok(orderService.createReview(orderId, accountId, req));
    }

    @GetMapping("/reviews/mine")
    public ResponseEntity<List<Long>> getMyReviewedProductIds(@AuthenticationPrincipal Jwt jwt) {
        Long accountId = Long.parseLong(jwt.getClaim("accountId").toString());
        return ResponseEntity.ok(orderService.getMyReviewedProductIds(accountId));
    }

    @GetMapping("/products/{productId}/reviews")
    public ResponseEntity<List<Map<String, Object>>> getProductReviews(@PathVariable Long productId) {
        return ResponseEntity.ok(orderService.getProductReviews(productId));
    }

    @GetMapping("/notifications")
    public ResponseEntity<List<Map<String, Object>>> getMyNotifications(@AuthenticationPrincipal Jwt jwt) {
        Long accountId = Long.parseLong(jwt.getClaim("accountId").toString());
        return ResponseEntity.ok(orderService.getNotifications(accountId));
    }

    @PatchMapping("/notifications/{notificationId}/read")
    public ResponseEntity<Map<String, Object>> markNotificationAsRead(
            @PathVariable Long notificationId,
            @AuthenticationPrincipal Jwt jwt) {
        Long accountId = Long.parseLong(jwt.getClaim("accountId").toString());
        return ResponseEntity.ok(orderService.markNotificationAsRead(notificationId, accountId));
    }

    @PostMapping("/orders/{orderId}/emails/{action}")
    public ResponseEntity<Map<String, Object>> syncOrderEmail(
            @PathVariable Long orderId,
            @PathVariable String action,
            @AuthenticationPrincipal Jwt jwt) {
        Long accountId = Long.parseLong(jwt.getClaim("accountId").toString());
        Map<String, Object> result = orderService.syncOrderEmail(orderId, accountId, action);
        return ResponseEntity.ok(result);
    }
}
