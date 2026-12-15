package nghia0106.Controller;


import nghia0106.DTO.DtoRequest;
import nghia0106.DTO.DtoResponse;
import nghia0106.Service.AdminService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@PreAuthorize("hasRole('MANAGER')")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    // ==================== DASHBOARD ====================
    @GetMapping("/stats")
    public ResponseEntity<DtoResponse.DashboardStats> getStats() {
        return ResponseEntity.ok(adminService.getDashboardStats());
    }

    @GetMapping("/stats/revenue")
    public ResponseEntity<List<Double>> getRevenue7Days() {
        return ResponseEntity.ok(adminService.getRevenue7Days());
    }

    @GetMapping("/stats/revenue-report")
    public ResponseEntity<Map<String, Object>> getRevenueReport(
            @RequestParam(defaultValue = "week") String period) {
        return ResponseEntity.ok(adminService.getRevenueReport(period));
    }

    @GetMapping("/stats/revenue/products")
    public ResponseEntity<List<Map<String, Object>>> getRevenueByProduct(
            @RequestParam(defaultValue = "week") String range) {
        return ResponseEntity.ok(adminService.getRevenueProducts(range));
    }

    @GetMapping("/stats/revenue-by-product")
    public ResponseEntity<List<Map<String, Object>>> getRevenueByProductLegacy(
            @RequestParam(defaultValue = "week") String range) {
        return ResponseEntity.ok(adminService.getRevenueProducts(range));
    }

    @GetMapping("/stats/revenue/export/pdf")
    public ResponseEntity<byte[]> exportRevenuePdf(
            @RequestParam(defaultValue = "week") String period) {
        byte[] data = adminService.exportRevenueReportPdf(period);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=bingchun-revenue-" + period + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(data);
    }

    @GetMapping("/stats/revenue/export/excel")
    public ResponseEntity<byte[]> exportRevenueExcel(
            @RequestParam(defaultValue = "week") String period) {
        byte[] data = adminService.exportRevenueReportExcel(period);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=bingchun-revenue-" + period + ".xlsx")
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(data);
    }

    @PostMapping({"/admin/reports/daily-email", "/admin/reports/send-daily", "/reports/daily-email"})
    public ResponseEntity<Map<String, Object>> sendDailyReport(@RequestBody(required = false) Map<String, Object> body) {
        String period = body != null && body.get("range") != null ? String.valueOf(body.get("range")) : "day";
        String dateValue = body != null && body.get("date") != null ? String.valueOf(body.get("date")) : null;
        LocalDate anchorDate = dateValue != null && !dateValue.isBlank() ? LocalDate.parse(dateValue) : LocalDate.now();
        return ResponseEntity.ok(adminService.sendRevenueReportEmail(period, anchorDate));
    }

    // ==================== ACCOUNTS ====================
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/accounts")
    public ResponseEntity<List<Map<String, Object>>> getAccounts(
            @RequestParam(required = false) Boolean active) {
        return ResponseEntity.ok(adminService.getAccounts(active));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/accounts/{id}")
    public ResponseEntity<Map<String, Object>> getAccount(@PathVariable Long id) {
        return ResponseEntity.ok(adminService.getAccountById(id));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/accounts")
    public ResponseEntity<Map<String, Object>> createAccount(@RequestBody DtoRequest.CreateAccountRequest req) {
        return ResponseEntity.ok(adminService.createAccount(req));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/accounts/{id}")
    public ResponseEntity<Map<String, Object>> updateAccount(@PathVariable Long id,
                                                             @RequestBody DtoRequest.UpdateAccountRequest req) {
        return ResponseEntity.ok(adminService.updateAccount(id, req));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/accounts/{id}")
    public ResponseEntity<Void> deleteAccount(@PathVariable Long id) {
        adminService.deleteAccount(id);
        return ResponseEntity.noContent().build();
    }

    // ==================== PRODUCTS ====================
    @GetMapping("/products")
    public ResponseEntity<List<DtoResponse.ProductResponse>> getProducts(
            @RequestParam(required = false) String search) {
        return ResponseEntity.ok(adminService.getProducts(search));
    }

    @GetMapping("/products/{id}")
    public ResponseEntity<DtoResponse.ProductResponse> getProduct(@PathVariable Long id) {
        return ResponseEntity.ok(adminService.getProductById(id));
    }

    @PostMapping("/products")
    public ResponseEntity<DtoResponse.ProductResponse> createProduct(@RequestBody DtoRequest.CreateProductRequest req) {
        return ResponseEntity.ok(adminService.createProduct(req));
    }

    @PatchMapping("/products/{id}")
    public ResponseEntity<DtoResponse.ProductResponse> updateProduct(@PathVariable Long id,
                                                                     @RequestBody DtoRequest.UpdateProductRequest req) {
        return ResponseEntity.ok(adminService.updateProduct(id, req));
    }
// ==================== GET CHI TIẾT (bổ sung) ====================

    @GetMapping("/categories/{id}")
    public ResponseEntity<Map<String, Object>> getCategory(@PathVariable Long id) {
        return ResponseEntity.ok(adminService.fetchCategoryById(id));
    }

    @GetMapping("/banners/{id}")
    public ResponseEntity<DtoResponse.BannerResponse> getBanner(@PathVariable Long id) {
        return ResponseEntity.ok(adminService.fetchBannerById(id));
    }

    @GetMapping("/promotions/{id}")
    public ResponseEntity<Map<String, Object>> getPromotion(@PathVariable Long id) {
        return ResponseEntity.ok(adminService.fetchPromotionById(id));
    }

    @GetMapping("/ingredients/{id}")
    public ResponseEntity<Map<String, Object>> getIngredient(@PathVariable Long id) {
        return ResponseEntity.ok(adminService.fetchIngredientById(id));
    }

    @GetMapping("/reviews/{id}")
    public ResponseEntity<DtoResponse.ReviewResponse> getReview(@PathVariable Long id) {
        return ResponseEntity.ok(adminService.fetchReviewById(id));
    }

    @GetMapping("/orders/{id}")
    public ResponseEntity<DtoResponse.OrderResponse> getOrder(@PathVariable Long id) {
        return ResponseEntity.ok(adminService.fetchOrderById(id));
    }
    @DeleteMapping("/products/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        adminService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }

    // ==================== CATEGORIES ====================
    @GetMapping("/categories")
    public ResponseEntity<List<Map<String, Object>>> getCategories(
            @RequestParam(required = false) Boolean active) {
        return ResponseEntity.ok(adminService.getCategories(active));
    }

    @PostMapping("/categories")
    public ResponseEntity<Map<String, Object>> createCategory(@RequestBody DtoRequest.CreateCategoryRequest req) {
        return ResponseEntity.ok(adminService.createCategory(req));
    }

    @PatchMapping("/categories/{id}")
    public ResponseEntity<Map<String, Object>> updateCategory(@PathVariable Long id,
                                                              @RequestBody Map<String, Object> updates) {
        return ResponseEntity.ok(adminService.updateCategory(id, updates));
    }

    @DeleteMapping("/categories/{id}")
    public ResponseEntity<Void> deleteCategory(@PathVariable Long id) {
        adminService.deleteCategory(id);
        return ResponseEntity.noContent().build();
    }

    // ==================== ORDERS ====================
    @GetMapping("/orders")
    public ResponseEntity<List<DtoResponse.OrderResponse>> getOrders(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "50") int limit) {
        return ResponseEntity.ok(adminService.getOrders(status, limit));
    }

    @PatchMapping("/orders/{id}")
    public ResponseEntity<DtoResponse.OrderResponse> updateOrderStatus(@PathVariable Long id,
                                                                       @RequestBody DtoRequest.UpdateOrderStatusRequest req) {
        return ResponseEntity.ok(adminService.updateOrderStatus(id, req.status()));
    }

    // ==================== BANNERS ====================
    @GetMapping("/banners")
    public ResponseEntity<List<DtoResponse.BannerResponse>> getBanners() {
        return ResponseEntity.ok(adminService.getBanners());
    }

    @PostMapping("/banners")
    public ResponseEntity<DtoResponse.BannerResponse> createBanner(@RequestBody DtoRequest.CreateBannerRequest req) {
        return ResponseEntity.ok(adminService.createBanner(req));
    }

    @PostMapping(value = "/banners/upload-image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Map<String, Object>> uploadBannerImage(@RequestParam("file") MultipartFile file) {
        String url = adminService.storeBannerImage(file);
        return ResponseEntity.ok(Map.of(
                "url", url,
                "imageUrl", url
        ));
    }

    @PatchMapping("/banners/{id}")
    public ResponseEntity<DtoResponse.BannerResponse> updateBanner(@PathVariable Long id,
                                                                   @RequestBody DtoRequest.UpdateBannerRequest req) {
        return ResponseEntity.ok(adminService.updateBanner(id, req));
    }

    @DeleteMapping("/banners/{id}")
    public ResponseEntity<Void> deleteBanner(@PathVariable Long id) {
        adminService.deleteBanner(id);
        return ResponseEntity.noContent().build();
    }

    // ==================== PROMOTIONS ====================
    @GetMapping("/promotions")
    public ResponseEntity<List<Map<String, Object>>> getPromotions() {
        return ResponseEntity.ok(adminService.getPromotions());
    }

    @PostMapping("/promotions")
    public ResponseEntity<Map<String, Object>> createPromotion(@Valid @RequestBody DtoRequest.CreatePromotionRequest req) {
        return ResponseEntity.ok(adminService.createPromotion(req));
    }

    @PatchMapping("/promotions/{id}")
    public ResponseEntity<Map<String, Object>> updatePromotion(@PathVariable Long id,
                                                               @Valid @RequestBody DtoRequest.UpdatePromotionRequest req) {
        return ResponseEntity.ok(adminService.updatePromotion(id, req));
    }

    @DeleteMapping("/promotions/{id}")
    public ResponseEntity<Void> deletePromotion(@PathVariable Long id) {
        adminService.deletePromotion(id);
        return ResponseEntity.noContent().build();
    }

    // ==================== REVIEWS ====================
    @GetMapping("/reviews")
    public ResponseEntity<List<DtoResponse.ReviewResponse>> getReviews(
            @RequestParam(required = false) Boolean active) {
        return ResponseEntity.ok(adminService.getReviews(active));
    }

    @PatchMapping("/reviews/{id}")
    public ResponseEntity<DtoResponse.ReviewResponse> toggleReview(@PathVariable Long id) {
        return ResponseEntity.ok(adminService.toggleReviewActive(id));
    }

    @PostMapping("/reviews/{id}/reply")
    public ResponseEntity<Map<String, Object>> replyReview(@PathVariable Long id,
                                                           @RequestBody DtoRequest.ReplyReviewRequest req,
                                                           @AuthenticationPrincipal Jwt jwt) {
        Long adminId = Long.parseLong(jwt.getClaim("accountId").toString());
        return ResponseEntity.ok(adminService.replyReview(id, adminId, req));
    }

    @DeleteMapping("/reviews/{id}")
    public ResponseEntity<Void> deleteReview(@PathVariable Long id) {
        adminService.deleteReview(id);
        return ResponseEntity.noContent().build();
    }

    // ==================== NOTIFICATIONS ====================
    @GetMapping("/notifications")
    public ResponseEntity<List<Map<String, Object>>> getNotifications() {
        return ResponseEntity.ok(adminService.getNotifications());
    }

    @PostMapping("/notifications")
    public ResponseEntity<Map<String, Object>> sendNotification(@RequestBody DtoRequest.SendNotificationRequest req) {
        return ResponseEntity.ok(adminService.sendNotification(req));
    }

    // ==================== INGREDIENTS ====================
    @GetMapping("/ingredients")
    public ResponseEntity<List<Map<String, Object>>> getIngredients() {
        return ResponseEntity.ok(adminService.getIngredients());
    }

    @PostMapping("/ingredients")
    public ResponseEntity<Map<String, Object>> createIngredient(@RequestBody DtoRequest.CreateIngredientRequest req) {
        return ResponseEntity.ok(adminService.createIngredient(req));
    }

    @DeleteMapping("/ingredients/{id}")
    public ResponseEntity<Void> deleteIngredient(@PathVariable Long id) {
        adminService.deleteIngredient(id);
        return ResponseEntity.noContent().build();
    }

    // ==================== AUDIT LOGS ====================
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/logs")
    public ResponseEntity<List<Map<String, Object>>> getLogs() {
        return ResponseEntity.ok(adminService.getAuditLogs());
    }

    // ==================== AUTH ====================
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @PostMapping("/auth/logout")
    public ResponseEntity<Void> logout() {
        // Việc logout có thể chỉ là xóa session/cookie phía client; ở đây chỉ trả về thành công
        return ResponseEntity.ok().build();
    }
}
