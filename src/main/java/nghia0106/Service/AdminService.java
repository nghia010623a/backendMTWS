package nghia0106.Service;

import jakarta.transaction.Transactional;
import nghia0106.Configuration.SqlInjectionGuard;
import nghia0106.DTO.DtoRequest;
import nghia0106.DTO.DtoRequest.*;
import nghia0106.DTO.DtoResponse;
import nghia0106.DTO.DtoResponse.*;
import nghia0106.Entity.*;
import nghia0106.Repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AdminService {

    @Autowired
    accountRepo accountRepo;
    @Autowired
    productRepo productRepo;
    @Autowired categoryRepo categoryRepo;
    private final OrderRepository orderRepo;
    private final OrderDetailRepository orderDetailRepo;
    private final bannerRepo bannerRepo;
    private final promotionRepo promoRepo;
    private final accountPromotionRepo promoTargetRepo;
    private final reviewRepo reviewRepo;
    private final ingredientRepo ingredientRepo;
    private final auditLogRepo auditLogRepo;
    private final AuditLogService auditLogService;
    private final ProductAdvisorService productAdvisorService;
    private final notificationRepo notifRepo;
    private final roleRepo roleRepo;
    private final SimpMessagingTemplate messagingTemplate;
    private final SqlInjectionGuard sqlInjectionGuard;
    private final userMailservice mailService;

    public AdminService(accountRepo accountRepo, productRepo productRepo,
                        categoryRepo categoryRepo, OrderRepository orderRepo,
                        OrderDetailRepository orderDetailRepo,
                        bannerRepo bannerRepo, promotionRepo promoRepo,
                        accountPromotionRepo accountPromotionRepo,
                        reviewRepo reviewRepo, ingredientRepo ingredientRepo,
                        auditLogRepo auditLogRepo, AuditLogService auditLogService,
                        ProductAdvisorService productAdvisorService,
                        notificationRepo notifRepo,
                        roleRepo roleRepo, SimpMessagingTemplate messagingTemplate,
                        SqlInjectionGuard sqlInjectionGuard,
                        userMailservice mailService) {
        this.accountRepo = accountRepo;
        this.productRepo = productRepo;
        this.categoryRepo = categoryRepo;
        this.orderRepo = orderRepo;
        this.orderDetailRepo = orderDetailRepo;
        this.bannerRepo = bannerRepo;
        this.promoRepo = promoRepo;
        this.promoTargetRepo = accountPromotionRepo;
        this.reviewRepo = reviewRepo;
        this.ingredientRepo = ingredientRepo;
        this.auditLogRepo = auditLogRepo;
        this.auditLogService = auditLogService;
        this.productAdvisorService = productAdvisorService;
        this.notifRepo = notifRepo;
        this.roleRepo = roleRepo;
        this.messagingTemplate = messagingTemplate;
        this.sqlInjectionGuard = sqlInjectionGuard;
        this.mailService = mailService;
    }

    private Map<String, Object> notificationToMap(Notification n) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", n.getNotificationId());
        map.put("title", n.getTitle());
        map.put("content", n.getContent());
        map.put("createdAt", n.getCreatedAt() != null ? n.getCreatedAt().toString() : "");
        map.put("read", Boolean.TRUE.equals(n.getIsRead()));
        map.put("to", n.getAccount() != null ? n.getAccount().getUsername() : "all");
        return map;
    }

    private Notification saveNotification(Account user, String title, String content) {
        Notification notif = new Notification();
        notif.setAccount(user);
        notif.setTitle(title);
        notif.setContent(content);
        notif.setCreatedAt(LocalDateTime.now());
        notif.setIsRead(false);
        return notifRepo.save(notif);
    }

    private List<Long> normalizeUserIds(List<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) return List.of();
        return userIds.stream()
                .filter(Objects::nonNull)
                .distinct()
                .toList();
    }

    private List<Account> resolveTargetAccounts(List<Long> userIds) {
        List<Long> ids = normalizeUserIds(userIds);
        if (ids.isEmpty()) return List.of();
        return accountRepo.findAllById(ids).stream()
                .filter(Objects::nonNull)
                .toList();
    }

    private void syncPromotionTargets(Promotion promo, List<Long> userIds) {
        if (promo == null || promo.getPromotionId() == null) return;
        promoTargetRepo.deleteByPromotionId(promo.getPromotionId());
        if (Boolean.TRUE.equals(promo.getApplyToAll())) return;

        List<Account> targets = resolveTargetAccounts(userIds);
        if (targets.isEmpty()) return;

        List<AccountPromotion> mappings = new ArrayList<>();
        for (Account account : targets) {
            AccountPromotion ap = new AccountPromotion();
            ap.setAccount(account);
            ap.setPromotion(promo);
            ap.setIsUsed(false);
            ap.setUsedAt(null);
            mappings.add(ap);
        }
        promoTargetRepo.saveAll(mappings);
    }

    private List<Map<String, Object>> mapPromotionTargets(Long promotionId) {
        return promoTargetRepo.findByPromotion_PromotionId(promotionId).stream()
                .map(ap -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("accountId", ap.getAccount() != null ? ap.getAccount().getAccountId() : null);
                    map.put("username", ap.getAccount() != null ? ap.getAccount().getUsername() : "");
                    map.put("email", ap.getAccount() != null ? ap.getAccount().getEmail() : "");
                    map.put("isUsed", ap.getIsUsed());
                    return map;
                })
                .collect(Collectors.toList());
    }

    private Map<String, Object> promotionToMap(Promotion p) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", p.getPromotionId());
        map.put("code", p.getCode());
        map.put("discountPercent", p.getDiscountPercent());
        map.put("pct", p.getDiscountPercent());
        map.put("quantity", p.getQuantity());
        map.put("qty", p.getQuantity());
        map.put("minOrderAmount", p.getMinOrderAmount() != null ? p.getMinOrderAmount() : 0);
        map.put("minAmount", p.getMinOrderAmount() != null ? p.getMinOrderAmount() : 0);
        map.put("applyToAll", Boolean.TRUE.equals(p.getApplyToAll()));
        map.put("scope", Boolean.TRUE.equals(p.getApplyToAll()) ? "all" : "selected");
        map.put("startDate", p.getStartDate() != null ? p.getStartDate().toString() : null);
        map.put("endDate", p.getEndDate() != null ? p.getEndDate().toString() : null);
        map.put("start", p.getStartDate() != null ? p.getStartDate().toString() : null);
        map.put("end", p.getEndDate() != null ? p.getEndDate().toString() : null);
        map.put("active", p.getIsActive());
        List<Map<String, Object>> targets = mapPromotionTargets(p.getPromotionId());
        map.put("targetUsers", targets);
        map.put("targetUserIds", targets.stream()
                .map(t -> t.get("accountId"))
                .filter(Objects::nonNull)
                .map(v -> Long.parseLong(String.valueOf(v)))
                .collect(Collectors.toList()));
        map.put("targetUserCount", targets.size());
        return map;
    }

    private String orderStatusLabel(String status) {
        if (status == null) return "không rõ";
        return switch (status.toLowerCase(Locale.ROOT)) {
            case "pending" -> "chờ xử lý";
            case "confirmed" -> "đã xác nhận";
            case "delivered", "completed" -> "hoàn thành";
            case "cancelled" -> "đã hủy";
            case "waiting_payment" -> "chờ thanh toán";
            default -> status;
        };
    }

    private void refreshProductRating(Long productId) {
        if (productId == null) return;
        productRepo.findById(productId).ifPresent(product -> {
            Double avg = reviewRepo.averageActiveRating(productId);
            product.setRating(avg == null ? 0 : (int) Math.round(avg));
            productRepo.save(product);
        });
    }

    // ==================== DASHBOARD ====================
    public DtoResponse.DashboardStats getDashboardStats() {
        long users = accountRepo.count();
        long orders = orderRepo.count();
        long products = productRepo.count();
        long promos = promoRepo.count();
        return new DtoResponse.DashboardStats(users, orders, products, promos);
    }

    public List<Double> getRevenue7Days() {
        // Giả định doanh thu 7 ngày gần nhất từ orders có amount và orderDate
        LocalDate today = LocalDate.now();
        List<Double> revenue = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            Double dayRevenue = orderRepo.sumAmountByOrderDate(date);
            revenue.add(dayRevenue != null ? dayRevenue / 1_000_000.0 : 0.0);
        }
        return revenue;
    }

    public Map<String, Object> getRevenueReport(String period) {
        return buildRevenueReport(period, LocalDate.now());
    }

    private List<Map<String, Object>> revenueProducts(LocalDateTime start, LocalDateTime end) {
        List<Object[]> rows = orderDetailRepo.revenueByProduct(start, end);
        List<Map<String, Object>> mapped = new ArrayList<>();
        for (Object[] row : rows) {
            Map<String, Object> item = new HashMap<>();
            item.put("productName", row.length > 0 && row[0] != null ? row[0] : "");
            item.put("revenue", row.length > 1 && row[1] instanceof Number ? ((Number) row[1]).doubleValue() : 0.0);
            item.put("quantity", row.length > 2 && row[2] instanceof Number ? ((Number) row[2]).longValue() : 0L);
            mapped.add(item);
        }
        return mapped;
    }

    public Map<String, Object> buildRevenueReport(String period, LocalDate anchorDate) {
        String mode = period == null || period.isBlank() ? "week" : period.toLowerCase(Locale.ROOT);
        LocalDate anchor = anchorDate != null ? anchorDate : LocalDate.now();
        LocalDateTime start = reportStart(mode, anchor);
        LocalDateTime end = reportEnd(mode, start);

        List<String> labels = new ArrayList<>();
        List<Double> values = new ArrayList<>();
        if ("day".equals(mode)) {
            for (int hour = 0; hour < 24; hour++) {
                LocalDateTime from = start.plusHours(hour);
                LocalDateTime to = from.plusHours(1);
                labels.add(String.format("%02d:00", hour));
                values.add(orderRepo.sumAmountBetween(from, to).doubleValue());
            }
        } else if ("month".equals(mode)) {
            LocalDate day = start.toLocalDate();
            while (day.isBefore(end.toLocalDate())) {
                labels.add(String.valueOf(day.getDayOfMonth()));
                values.add(orderRepo.sumAmountBetween(day.atStartOfDay(), day.plusDays(1).atStartOfDay()).doubleValue());
                day = day.plusDays(1);
            }
        } else {
            LocalDate day = start.toLocalDate();
            for (int i = 0; i < 7; i++) {
                labels.add(day.plusDays(i).format(DateTimeFormatter.ofPattern("dd/MM")));
                values.add(orderRepo.sumAmountBetween(day.plusDays(i).atStartOfDay(), day.plusDays(i + 1).atStartOfDay()).doubleValue());
            }
        }

        List<Map<String, Object>> products = revenueProducts(start, end);
        BigDecimal total = orderRepo.sumAmountBetween(start, end);
        long orderCount = orderRepo.countOrdersBetween(start, end);

        return Map.of(
                "period", mode,
                "from", start.toString(),
                "to", end.toString(),
                "labels", labels,
                "values", values,
                "totalRevenue", total.doubleValue(),
                "orderCount", orderCount,
                "products", products
        );
    }

    public List<Map<String, Object>> getRevenueProducts(String period) {
        String mode = period == null || period.isBlank() ? "week" : period.toLowerCase(Locale.ROOT);
        LocalDate anchor = LocalDate.now();
        LocalDateTime start = reportStart(mode, anchor);
        LocalDateTime end = reportEnd(mode, start);
        return revenueProducts(start, end);
    }

    public byte[] exportRevenueReportExcel(String period) {
        Map<String, Object> report = buildRevenueReport(period, LocalDate.now());
        List<String> labels = (List<String>) report.getOrDefault("labels", List.of());
        List<Double> values = (List<Double>) report.getOrDefault("values", List.of());
        List<Map<String, Object>> products = (List<Map<String, Object>>) report.getOrDefault("products", List.of());
        try (Workbook wb = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet summary = wb.createSheet("Summary");
            Row r0 = summary.createRow(0);
            r0.createCell(0).setCellValue("Bao cao doanh thu");
            r0.createCell(1).setCellValue(String.valueOf(report.getOrDefault("period", "week")));

            Row r1 = summary.createRow(1);
            r1.createCell(0).setCellValue("Tu");
            r1.createCell(1).setCellValue(String.valueOf(report.getOrDefault("from", "")));
            Row r2 = summary.createRow(2);
            r2.createCell(0).setCellValue("Den");
            r2.createCell(1).setCellValue(String.valueOf(report.getOrDefault("to", "")));
            Row r3 = summary.createRow(3);
            r3.createCell(0).setCellValue("Tong doanh thu");
            r3.createCell(1).setCellValue(((Number) report.getOrDefault("totalRevenue", 0)).doubleValue());
            Row r4 = summary.createRow(4);
            r4.createCell(0).setCellValue("So don hang");
            r4.createCell(1).setCellValue(((Number) report.getOrDefault("orderCount", 0)).doubleValue());

            Row header = summary.createRow(6);
            header.createCell(0).setCellValue("Nhan");
            header.createCell(1).setCellValue("Doanh thu");
            for (int i = 0; i < labels.size(); i++) {
                Row summaryRow = summary.createRow(7 + i);
                summaryRow.createCell(0).setCellValue(labels.get(i));
                summaryRow.createCell(1).setCellValue(values.size() > i ? values.get(i) : 0);
            }

            Sheet productSheet = wb.createSheet("Products");
            Row ph = productSheet.createRow(0);
            ph.createCell(0).setCellValue("San pham");
            ph.createCell(1).setCellValue("So luong");
            ph.createCell(2).setCellValue("Doanh thu");
            int rowIdx = 1;
            for (Map<String, Object> productRow : products) {
                Row sheetRow = productSheet.createRow(rowIdx++);
                sheetRow.createCell(0).setCellValue(String.valueOf(productRow.getOrDefault("productName", "")));
                sheetRow.createCell(1).setCellValue(((Number) productRow.getOrDefault("quantity", 0)).doubleValue());
                sheetRow.createCell(2).setCellValue(((Number) productRow.getOrDefault("revenue", 0)).doubleValue());
            }

            summary.autoSizeColumn(0);
            summary.autoSizeColumn(1);
            productSheet.autoSizeColumn(0);
            productSheet.autoSizeColumn(1);
            productSheet.autoSizeColumn(2);
            wb.write(out);
            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Khong xuat duoc Excel", e);
        }
    }

    public byte[] exportRevenueReportPdf(String period) {
        Map<String, Object> report = buildRevenueReport(period, LocalDate.now());
        List<String> labels = (List<String>) report.getOrDefault("labels", List.of());
        List<Double> values = (List<Double>) report.getOrDefault("values", List.of());
        List<Map<String, Object>> products = (List<Map<String, Object>>) report.getOrDefault("products", List.of());

        try (PDDocument doc = new PDDocument(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            PDPage page = new PDPage(PDRectangle.A4);
            doc.addPage(page);
            try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
                cs.beginText();
                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 15);
                cs.newLineAtOffset(40, 780);
                cs.showText("BingChun Revenue Report");
                cs.endText();

                cs.beginText();
                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 10);
                cs.newLineAtOffset(40, 760);
                cs.showText("Period: " + report.getOrDefault("period", "week"));
                cs.newLineAtOffset(0, -14);
                cs.showText("From: " + report.getOrDefault("from", ""));
                cs.newLineAtOffset(0, -14);
                cs.showText("To: " + report.getOrDefault("to", ""));
                cs.newLineAtOffset(0, -14);
                cs.showText("Total revenue: " + report.getOrDefault("totalRevenue", 0));
                cs.newLineAtOffset(0, -14);
                cs.showText("Order count: " + report.getOrDefault("orderCount", 0));
                cs.endText();

                cs.beginText();
                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 12);
                cs.newLineAtOffset(40, 660);
                cs.showText("Labels / Revenue");
                cs.endText();

                float y = 640;
                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 10);
                for (int i = 0; i < labels.size(); i++) {
                    if (y < 80) break;
                    cs.beginText();
                    cs.newLineAtOffset(40, y);
                    cs.showText(labels.get(i) + " : " + (values.size() > i ? values.get(i) : 0));
                    cs.endText();
                    y -= 14;
                }

                y -= 10;
                cs.beginText();
                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 12);
                cs.newLineAtOffset(40, y);
                cs.showText("Top products");
                cs.endText();
                y -= 18;
                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 10);
                for (Map<String, Object> row : products) {
                    if (y < 60) break;
                    String line = String.valueOf(row.getOrDefault("productName", "")) + " | qty: "
                            + row.getOrDefault("quantity", 0) + " | revenue: "
                            + row.getOrDefault("revenue", 0);
                    cs.beginText();
                    cs.newLineAtOffset(40, y);
                    cs.showText(line);
                    cs.endText();
                    y -= 14;
                }
            }
            doc.save(out);
            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Khong xuat duoc PDF", e);
        }
    }

    public Map<String, Object> sendRevenueReportEmail(String period, LocalDate anchorDate) {
        Map<String, Object> report = buildRevenueReport(period, anchorDate);
        String mode = String.valueOf(report.getOrDefault("period", "week"));
        String from = String.valueOf(report.getOrDefault("from", ""));
        String to = String.valueOf(report.getOrDefault("to", ""));
        StringBuilder lines = new StringBuilder();
        List<String> labels = (List<String>) report.getOrDefault("labels", List.of());
        List<Double> values = (List<Double>) report.getOrDefault("values", List.of());
        for (int i = 0; i < labels.size(); i++) {
            lines.append("- ").append(labels.get(i)).append(": ")
                    .append(i < values.size() ? values.get(i).intValue() : 0).append("đ\n");
        }
        List<Map<String, Object>> products = (List<Map<String, Object>>) report.getOrDefault("products", List.of());
        String productLines = products.isEmpty()
                ? "Khong co san pham phat sinh doanh thu."
                : products.stream().map(row -> "- " + row.getOrDefault("productName", "")
                + ": " + row.getOrDefault("quantity", 0) + " ly, "
                + row.getOrDefault("revenue", 0) + "đ").collect(Collectors.joining("\n"));

        String subject = "BingChun - Báo cáo doanh thu " + mode + " (" + anchorDate + ")";
        String timeRows = ((List<String>) report.getOrDefault("labels", List.of())).stream()
                .map(label -> {
                    int idx = ((List<String>) report.getOrDefault("labels", List.of())).indexOf(label);
                    double value = idx >= 0 && idx < values.size() ? values.get(idx) : 0;
                    return """
                            <tr>
                              <td style="padding:12px 14px;border-bottom:1px solid #e2e8f0">%s</td>
                              <td style="padding:12px 14px;border-bottom:1px solid #e2e8f0;text-align:right;font-weight:700;color:#006977">%,.0fđ</td>
                            </tr>
                            """.formatted(label, value);
                }).collect(Collectors.joining());
        String productRows = products.isEmpty()
                ? """
                  <tr><td colspan="3" style="padding:18px;text-align:center;color:#64748b">Không có sản phẩm phát sinh doanh thu.</td></tr>
                  """
                : products.stream().map(row -> """
                        <tr>
                          <td style="padding:12px 14px;border-bottom:1px solid #e2e8f0">%s</td>
                          <td style="padding:12px 14px;border-bottom:1px solid #e2e8f0;text-align:center;font-weight:700">%s</td>
                          <td style="padding:12px 14px;border-bottom:1px solid #e2e8f0;text-align:right;font-weight:700;color:#006977">%sđ</td>
                        </tr>
                        """.formatted(
                        String.valueOf(row.getOrDefault("productName", "")),
                        String.valueOf(row.getOrDefault("quantity", 0)),
                        String.valueOf(row.getOrDefault("revenue", 0))
                )).collect(Collectors.joining());
        String content = """
                <div style="margin:0;background:#f4f8fb;padding:24px 0;font-family:Arial,Helvetica,sans-serif;color:#0f172a">
                  <div style="max-width:760px;margin:0 auto;background:#fff;border-radius:24px;overflow:hidden;box-shadow:0 18px 50px rgba(15,23,42,.12)">
                    <div style="padding:28px 32px;background:linear-gradient(135deg,#006977,#38bdf8);color:#fff">
                      <div style="font-size:12px;letter-spacing:.18em;text-transform:uppercase;font-weight:700;opacity:.85">BingChun Report</div>
                      <h2 style="margin:10px 0 0;font-size:28px;line-height:1.2">Báo cáo doanh thu %s</h2>
                      <p style="margin:10px 0 0;font-size:15px;line-height:1.7;opacity:.95">Chu kỳ %s, từ %s đến %s.</p>
                    </div>
                    <div style="padding:28px 32px">
                      <div style="display:grid;grid-template-columns:repeat(3,1fr);gap:12px;margin-bottom:20px">
                        <div style="background:#f8fafc;border:1px solid #e2e8f0;border-radius:18px;padding:14px 16px">
                          <div style="font-size:12px;color:#64748b;font-weight:700;text-transform:uppercase;letter-spacing:.08em">Tổng doanh thu</div>
                          <div style="margin-top:6px;font-size:16px;font-weight:800;color:#006977">%,dđ</div>
                        </div>
                        <div style="background:#f8fafc;border:1px solid #e2e8f0;border-radius:18px;padding:14px 16px">
                          <div style="font-size:12px;color:#64748b;font-weight:700;text-transform:uppercase;letter-spacing:.08em">Số đơn hàng</div>
                          <div style="margin-top:6px;font-size:16px;font-weight:800;color:#0f172a">%d</div>
                        </div>
                        <div style="background:#f8fafc;border:1px solid #e2e8f0;border-radius:18px;padding:14px 16px">
                          <div style="font-size:12px;color:#64748b;font-weight:700;text-transform:uppercase;letter-spacing:.08em">Ngày gửi</div>
                          <div style="margin-top:6px;font-size:16px;font-weight:800;color:#0f172a">%s</div>
                        </div>
                      </div>
                      <div style="display:grid;grid-template-columns:1fr 1fr;gap:18px">
                        <div>
                          <div style="font-size:18px;font-weight:800;margin:0 0 12px;color:#0f172a">Theo mốc thời gian</div>
                          <table style="width:100%%;border-collapse:collapse;border:1px solid #e2e8f0;border-radius:18px;overflow:hidden">
                            <thead><tr style="background:#f8fafc"><th style="text-align:left;padding:12px 14px;font-size:12px;text-transform:uppercase;letter-spacing:.08em;color:#64748b">Mốc</th><th style="text-align:right;padding:12px 14px;font-size:12px;text-transform:uppercase;letter-spacing:.08em;color:#64748b">Doanh thu</th></tr></thead>
                            <tbody>%s</tbody>
                          </table>
                        </div>
                        <div>
                          <div style="font-size:18px;font-weight:800;margin:0 0 12px;color:#0f172a">Theo sản phẩm</div>
                          <table style="width:100%%;border-collapse:collapse;border:1px solid #e2e8f0;border-radius:18px;overflow:hidden">
                            <thead><tr style="background:#f8fafc"><th style="text-align:left;padding:12px 14px;font-size:12px;text-transform:uppercase;letter-spacing:.08em;color:#64748b">Sản phẩm</th><th style="text-align:center;padding:12px 14px;font-size:12px;text-transform:uppercase;letter-spacing:.08em;color:#64748b">SL</th><th style="text-align:right;padding:12px 14px;font-size:12px;text-transform:uppercase;letter-spacing:.08em;color:#64748b">Doanh thu</th></tr></thead>
                            <tbody>%s</tbody>
                          </table>
                        </div>
                      </div>
                    </div>
                  </div>
                </div>
                """.formatted(
                mode,
                mode,
                from,
                to,
                ((Number) report.getOrDefault("totalRevenue", 0)).intValue(),
                ((Number) report.getOrDefault("orderCount", 0)).intValue(),
                anchorDate.toString(),
                timeRows,
                productRows
        );

        List<Account> admins = accountRepo.findByRole_RoleNameIgnoreCase("ADMIN");
        int sent = 0;
        for (Account admin : admins) {
            if (admin.getEmail() != null && !admin.getEmail().isBlank()) {
                mailService.sendHtmlMail(admin.getEmail(), subject, content);
                sent++;
            }
        }
        return Map.of(
                "status", "sent",
                "sent", sent,
                "period", mode,
                "date", anchorDate.toString()
        );
    }

    private LocalDateTime reportStart(String period) {
        return reportStart(period, LocalDate.now());
    }

    private LocalDateTime reportStart(String period, LocalDate anchorDate) {
        LocalDate today = anchorDate != null ? anchorDate : LocalDate.now();
        return switch (period) {
            case "day" -> today.atStartOfDay();
            case "month" -> today.withDayOfMonth(1).atStartOfDay();
            default -> today.with(DayOfWeek.MONDAY).atStartOfDay();
        };
    }

    private LocalDateTime reportEnd(String period, LocalDateTime start) {
        return switch (period) {
            case "day" -> start.plusDays(1);
            case "month" -> start.plusMonths(1);
            default -> start.plusDays(7);
        };
    }
// ==================== FETCH SINGLE (bổ sung) ====================

    public Map<String, Object> fetchCategoryById(Long id) {
        Category cat = categoryRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Category not found"));
        Map<String, Object> map = new HashMap<>();
        map.put("id", cat.getCategoryId());
        map.put("name", cat.getCategoryName());
        map.put("desc", cat.getDescription());
        map.put("active", cat.getIsActive()); // hoặc cat.isActive() tùy entity
        return map;
    }

    public BannerResponse fetchBannerById(Long id) {
        Banner b = bannerRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Banner not found"));
        return new BannerResponse(
                b.getBannerId(), b.getBannerName(), b.getBannerSite(),
                b.getPriority() != null ? b.getPriority().intValue() : 1,
                b.getIsActive(),
                "linear-gradient(135deg,#7dd3fc,#38bdf8)",
                b.getBannerImage(), b.getDescription());
    }

    @Transactional
    public Map<String, Object> fetchPromotionById(Long id) {
        Promotion p = promoRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Promotion not found"));
        return promotionToMap(p);
    }

    public Map<String, Object> fetchIngredientById(Long id) {
        Ingredient i = ingredientRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Ingredient not found"));
        Map<String, Object> map = new HashMap<>();
        map.put("id", i.getIngredientId()); // hoặc i.getIngredientId()
        map.put("name", i.getIngredientName());
        map.put("stock", i.getStockQuantity());
        map.put("unit", i.getUnit());
        map.put("active", i.getIsActive());
        return map;
    }

    public ReviewResponse fetchReviewById(Long id) {
        Review r = reviewRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Review not found"));
        return new ReviewResponse(
                r.getReviewId(),
                r.getProduct() != null ? r.getProduct().getProductName() : "",
                r.getAccount() != null ? r.getAccount().getUsername() : "",
                r.getRating(),
                r.getContent(),
                r.getIsActive()); // hoặc r.isActive()
    }

    public OrderResponse fetchOrderById(Long id) {
        Order o = orderRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        String method = o.getOrderMethod() != null ? o.getOrderMethod().name() : "delivery";
        return new OrderResponse(
                o.getOrderId(),
                o.getAccount() != null ? o.getAccount().getUsername() : "N/A",
                o.getOrderDate() != null ? o.getOrderDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")) : "",
                method,
                o.getAmount() != null ? o.getAmount().doubleValue() : 0.0,
                o.getStatus());
    }
    // ==================== ACCOUNTS ====================
    public List<Map<String, Object>> getAccounts(Boolean active) {
        List<Account> accounts;
        if (active == null) accounts = accountRepo.findAll();
        else if (active) accounts = accountRepo.findByIsActiveFalse();
        else accounts = accountRepo.findByIsActiveFalse();

        return accounts.stream().map(a -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", a.getId());
            map.put("username", a.getUsername());
            map.put("email", a.getEmail());
            map.put("role", a.getRole() != null ? a.getRole().getRoleName() : "Khách hàng");
            map.put("point", a.getPoint());
            map.put("active", a.getIsActive());
            return map;
        }).collect(Collectors.toList());
    }
//    public List<Map<String, Object>> getAccounts(Boolean active) {
//        List<Account> accounts;
//        if (active == null) accounts = accountRepo.findAll();
//        else if (active) accounts = accountRepo.findByActiveTrue();
//        else accounts = accountRepo.findByActiveFalse();
//
//        return accounts.stream().map(a -> {
//            Map<String, Object> map = new HashMap<>();
//            map.put("id", a.getAccountId());  // <-- sửa thành getAccountId() nếu entity dùng accountId
//            map.put("username", a.getUsername());
//            map.put("email", a.getEmail());
//            map.put("role", a.getRole() != null ? a.getRole().getRoleName() : "Khách hàng");
//            map.put("point", a.getPoint());
//            map.put("active", a.getIsActive()); // getter isActive()
//            return map;
//        }).collect(Collectors.toList());
//    }

    public Map<String, Object> getAccountById(Long id) {
        Account a = accountRepo.findById(id).orElseThrow();
        Map<String, Object> map = new HashMap<>();
        map.put("id", a.getAccountId());
        map.put("username", a.getUsername());
        map.put("email", a.getEmail());
        map.put("role", a.getRole() != null ? a.getRole().getRoleName() : null);
        map.put("point", a.getPoint());
        map.put("active", a.getIsActive());
        return map;
    }

    private Role resolveRole(String roleInput) {
        String normalized = roleInput == null ? "USER" : roleInput.trim();
        if (normalized.isEmpty() || "Khách hàng".equalsIgnoreCase(normalized) || "USER".equalsIgnoreCase(normalized)) {
            normalized = "USER";
        } else if ("Quản lý".equalsIgnoreCase(normalized) || "Nhân viên".equalsIgnoreCase(normalized) || "MANAGER".equalsIgnoreCase(normalized)) {
            normalized = "MANAGER";
        } else if ("Admin".equalsIgnoreCase(normalized) || "ADMIN".equalsIgnoreCase(normalized)) {
            normalized = "ADMIN";
        }
        String finalRole = normalized;
        return roleRepo.findByRoleNameIgnoreCase(finalRole)
                .orElseThrow(() -> new IllegalArgumentException("Vai trò không hợp lệ: " + finalRole));
    }

    @Transactional
    public Map<String, Object> createAccount(CreateAccountRequest req) {
        Account account = new Account();
        account.setUsername(req.username());
        account.setEmail(req.email());
        account.setPassword(req.password());
        Role role = resolveRole(req.role());
        account.setRole(role);
        account.setCreateAt(LocalDateTime.now());
        account.setIsActive(true);
        account = accountRepo.save(account);
        auditLogService.log("Tạo tài khoản: " + account.getUsername());
        return getAccountById(account.getAccountId());
    }

    @Transactional
    public Map<String, Object> updateAccount(Long id, UpdateAccountRequest req) {
        Account a = accountRepo.findById(id).orElseThrow();
        if (req.active() != null) a.setIsActive(req.active());  // setActive
        if (req.email() != null) a.setEmail(req.email());
        if (req.point() != null) a.setPoint(req.point());
        if (req.role() != null) {
            a.setRole(resolveRole(req.role()));
        }
        accountRepo.save(a);
        auditLogService.log("Cập nhật tài khoản ID " + id);
        return getAccountById(id);
    }


    // ==================== PRODUCTS ====================
    public List<DtoResponse.ProductResponse> getProducts(String search) {
        if (sqlInjectionGuard.isSuspicious(search)) {
            throw new IllegalArgumentException("Từ khóa tìm kiếm không hợp lệ");
        }
        List<Product> products;
        if (search != null && !search.isEmpty()) {
            products = productRepo.findByProductNameContainingIgnoreCase(search);
        } else {
            products = productRepo.findAll();
        }
        return products.stream().map(p -> new ProductResponse(
                p.getProductId(), p.getProductName(),
                p.getCategory() != null ? p.getCategory().getCategoryName() : "",
                p.getPrice(), p.getQuantity() != null ? p.getQuantity() : 100, p.getRating(), p.getIsActive()
        )).collect(Collectors.toList());
    }

    public DtoResponse.ProductResponse getProductById(Long id) {
        Product p = productRepo.findById(id).orElseThrow();
        return new DtoResponse.ProductResponse(p.getProductId(), p.getProductName(),
                p.getCategory() != null ? p.getCategory().getCategoryName() : "",
                p.getPrice(), p.getQuantity() != null ? p.getQuantity() : 100, p.getRating(), p.getIsActive());
    }

    @Transactional
    public DtoResponse.ProductResponse createProduct(DtoRequest.CreateProductRequest req) {
        Product p = new Product();
        p.setProductName(req.name());
        p.setPrice(req.price());
        p.setQuantity(req.quantity() != null ? req.quantity() : 100);
        p.setDescription(req.description());
        p.setIsActive(true);
        if (req.categoryId() != null) {
            Category cat = categoryRepo.findById(req.categoryId()).orElseThrow();
            p.setCategory(cat);
        }
        p = productRepo.save(p);
        auditLogService.log("Tạo sản phẩm: " + p.getProductName());
        productAdvisorService.refreshCatalog();
        return getProductById(p.getProductId());
    }

    @Transactional
    public DtoResponse.ProductResponse updateProduct(Long id, DtoRequest.UpdateProductRequest req) {
        Product p = productRepo.findById(id).orElseThrow();
        if (req.active() != null) p.setIsActive(req.active());
        if (req.name() != null) p.setProductName(req.name());
        if (req.price() != null) p.setPrice(req.price());
        if (req.quantity() != null) p.setQuantity(req.quantity());
        if (req.description() != null) p.setDescription(req.description());
        productRepo.save(p);
        auditLogService.log("Cập nhật sản phẩm ID " + id);
        productAdvisorService.refreshCatalog();
        return getProductById(id);
    }

    @Transactional
    public void deleteProduct(Long id) {
        productRepo.findById(id).ifPresent(p ->
                auditLogService.log("Xóa sản phẩm: " + p.getProductName()));
        productRepo.deleteById(id);
    }

    // ==================== CATEGORIES ====================
    public List<Map<String, Object>> getCategories(Boolean active) {
        List<Category> cats;
        if (active == null) cats = categoryRepo.findAll();
        else if (active) cats = categoryRepo.findByIsActiveTrue();
        else cats = categoryRepo.findByIsActiveFalse();
        return cats.stream().map(c -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", c.getCategoryId());
            map.put("name", c.getCategoryName());
            map.put("desc", c.getDescription());
            map.put("active", c.getIsActive());
            return map;
        }).collect(Collectors.toList());
    }

    @Transactional
    public Map<String, Object> createCategory(DtoRequest.CreateCategoryRequest req) {
        Category cat = new Category();
        cat.setCategoryName(req.name());
        cat.setDescription(req.description());
        cat.setIsActive(true);
        cat = categoryRepo.save(cat);
        auditLogService.log("Tạo danh mục: " + cat.getCategoryName());
        Map<String, Object> map = new HashMap<>();
        map.put("id", cat.getCategoryId());
        map.put("name", cat.getCategoryName());
        map.put("desc", cat.getDescription());
        map.put("active", cat.getIsActive());
        return map;
    }

    @Transactional
    public Map<String, Object> updateCategory(Long id, Map<String, Object> updates) {
        Category cat = categoryRepo.findById(id).orElseThrow();
        if (updates.containsKey("active")) cat.setIsActive((Boolean) updates.get("active"));
        if (updates.containsKey("name")) cat.setCategoryName((String) updates.get("name"));
        if (updates.containsKey("desc")) cat.setDescription((String) updates.get("desc"));
        categoryRepo.save(cat);
        auditLogService.log("Cập nhật danh mục ID " + id);
        return Map.of("id", cat.getCategoryId(), "name", cat.getCategoryName(), "active", cat.getIsActive());
    }

    @Transactional
    public void deleteCategory(Long id) {
        categoryRepo.findById(id).ifPresent(c ->
                auditLogService.log("Xóa danh mục: " + c.getCategoryName()));
        categoryRepo.deleteById(id);
    }

    // ==================== ORDERS ====================
    public List<DtoResponse.OrderResponse> getOrders(String status, int limit) {
        List<Order> orders;
        if (status != null && !status.equals("all")) {
            orders = orderRepo.findByStatus(status);
        } else {
            orders = orderRepo.findAll();
        }
        // Giới hạn nếu cần
        if (limit > 0 && orders.size() > limit) orders = orders.subList(0, limit);

        return orders.stream().map(o -> {
            String method = o.getOrderMethod() != null ? o.getOrderMethod().name() : "delivery";
            return new OrderResponse(o.getOrderId(),
                    o.getAccount() != null ? o.getAccount().getUsername() : "N/A",
                    o.getOrderDate() != null ? o.getOrderDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")) : "",
                    method,
                    o.getAmount() != null ? o.getAmount().doubleValue() : 0.0,
                    o.getStatus());
        }).collect(Collectors.toList());
    }

    @Transactional
    public DtoResponse.OrderResponse updateOrderStatus(Long id, String status) {
        Order order = orderRepo.findById(id).orElseThrow();
        auditLogService.log("Cập nhật đơn hàng #" + id + " → " + status);
        order.setStatus(status);
        orderRepo.save(order);
        if (order.getAccount() != null) {
            String title = "Cập nhật đơn hàng #" + order.getOrderId();
            String content = "Đơn hàng của bạn đã chuyển sang trạng thái " + orderStatusLabel(status) + ".";
            Notification notif = saveNotification(order.getAccount(), title, content);
            Map<String, Object> payload = notificationToMap(notif);
            payload.put("type", "ORDER_STATUS");
            payload.put("orderId", order.getOrderId());
            messagingTemplate.convertAndSend("/noticeonly/user/" + order.getAccount().getUsername(), payload);
            messagingTemplate.convertAndSend("/noticeall/admin/orders", Map.of(
                    "type", "ORDER_STATUS_UPDATED",
                    "title", title,
                    "content", content,
                    "orderId", order.getOrderId(),
                    "account", order.getAccount().getUsername(),
                    "amount", order.getAmount() != null ? order.getAmount().doubleValue() : 0.0,
                    "status", order.getStatus(),
                    "createdAt", LocalDateTime.now().toString()
            ));
            if ("confirmed".equalsIgnoreCase(status)
                    && order.getAccount().getEmail() != null
                    && !order.getAccount().getEmail().isBlank()) {
                String mailHtml = """
                        <div style="margin:0;background:#f4f8fb;padding:24px 0;font-family:Arial,Helvetica,sans-serif;color:#0f172a">
                          <div style="max-width:680px;margin:0 auto;background:#fff;border-radius:24px;overflow:hidden;box-shadow:0 18px 50px rgba(15,23,42,.12)">
                            <div style="padding:28px 32px;background:linear-gradient(135deg,#006977,#38bdf8);color:#fff">
                              <div style="font-size:12px;letter-spacing:.18em;text-transform:uppercase;font-weight:700;opacity:.85">BingChun</div>
                              <h2 style="margin:10px 0 0;font-size:28px;line-height:1.2">Đơn hàng #%d đã được xác nhận</h2>
                            </div>
                            <div style="padding:28px 32px">
                              <p style="font-size:15px;line-height:1.8;color:#475569;margin:0 0 18px">Xin chào %s, đơn hàng của bạn đã được chúng tôi xác nhận và đang được chuẩn bị.</p>
                              <div style="display:grid;grid-template-columns:repeat(2,1fr);gap:12px">
                                <div style="background:#f8fafc;border:1px solid #e2e8f0;border-radius:18px;padding:14px 16px">
                                  <div style="font-size:12px;color:#64748b;font-weight:700;text-transform:uppercase;letter-spacing:.08em">Mã đơn</div>
                                  <div style="margin-top:6px;font-size:16px;font-weight:800;color:#0f172a">#%d</div>
                                </div>
                                <div style="background:#f8fafc;border:1px solid #e2e8f0;border-radius:18px;padding:14px 16px">
                                  <div style="font-size:12px;color:#64748b;font-weight:700;text-transform:uppercase;letter-spacing:.08em">Tổng tiền</div>
                                  <div style="margin-top:6px;font-size:16px;font-weight:800;color:#006977">%,dđ</div>
                                </div>
                              </div>
                            </div>
                          </div>
                        </div>
                        """.formatted(
                        order.getOrderId(),
                        order.getAccount().getUsername(),
                        order.getOrderId(),
                        order.getAmount() != null ? order.getAmount().intValue() : 0
                );
                mailService.sendHtmlMail(
                        order.getAccount().getEmail(),
                        "BingChun - Đơn hàng #" + order.getOrderId() + " đã được xác nhận",
                        mailHtml
                );
            }
        }
        return new DtoResponse.OrderResponse(order.getOrderId(),
                order.getAccount() != null ? order.getAccount().getUsername() : "N/A",
                order.getOrderDate() != null ? order.getOrderDate().toLocalDate().toString() : "",
                order.getOrderMethod() != null ? order.getOrderMethod().name() : "delivery",
                order.getAmount() != null ? order.getAmount().doubleValue() : 0.0,
                order.getStatus());
    }

    // ==================== BANNERS ====================
    public List<BannerResponse> getBanners() {
        return bannerRepo.findAll().stream().map(b -> new BannerResponse(
                b.getBannerId(), b.getBannerName(), b.getBannerSite(),
                b.getPriority() != null ? b.getPriority() : 1,
                b.getIsActive(),
                "linear-gradient(135deg,#7dd3fc,#38bdf8)", // placeholder
                b.getBannerImage(), b.getDescription()
        )).collect(Collectors.toList());
    }

    @Transactional
    public BannerResponse createBanner(CreateBannerRequest req) {
        Banner b = new Banner();
        b.setBannerName(req.bannerName());
        b.setDescription(req.description());
        b.setBannerImage(req.bannerImage());
        b.setBannerSite(req.bannerSite());
        b.setPriority(req.priority() != null ? req.priority().byteValue() : (byte) 1);
        b.setIsActive(true);
        b.setCreateAt(LocalDateTime.now());
        b = bannerRepo.save(b);
        auditLogService.log("Tạo banner: " + b.getBannerName());
        return new BannerResponse(b.getBannerId(), b.getBannerName(), b.getBannerSite(),
                b.getPriority(), b.getIsActive(), "linear-gradient(...)", b.getBannerImage(), b.getDescription());
    }

    public String storeBannerImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new RuntimeException("Chưa chọn file ảnh");
        }
        try {
            String original = file.getOriginalFilename() != null ? file.getOriginalFilename() : "banner";
            String ext = "";
            int dot = original.lastIndexOf('.');
            if (dot >= 0) {
                ext = original.substring(dot).toLowerCase(Locale.ROOT);
            }
            String safeName = "banner-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 8) + ext;
            File dir = new File(System.getProperty("user.dir"), "src/main/resources/static/uploads/banners");
            if (!dir.exists() && !dir.mkdirs()) {
                throw new RuntimeException("Không tạo được thư mục lưu banner");
            }
            Path target = new File(dir, safeName).toPath();
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
            return "/uploads/banners/" + safeName;
        } catch (IOException e) {
            throw new RuntimeException("Không lưu được ảnh banner", e);
        }
    }

    @Transactional
    public BannerResponse updateBanner(Long id, UpdateBannerRequest req) {
        Banner b = bannerRepo.findById(id).orElseThrow();
        if (req.active() != null) b.setIsActive(req.active());
        if (req.bannerName() != null) b.setBannerName(req.bannerName());
        if (req.description() != null) b.setDescription(req.description());
        if (req.bannerImage() != null) b.setBannerImage(req.bannerImage());
        if (req.bannerSite() != null) b.setBannerSite(req.bannerSite());
        if (req.priority() != null) b.setPriority(req.priority());
        bannerRepo.save(b);
        auditLogService.log("Cập nhật banner ID " + id);
        return new BannerResponse(b.getBannerId(), b.getBannerName(), b.getBannerSite(),
                b.getPriority(), b.getIsActive(), "linear-gradient(...)", b.getBannerImage(), b.getDescription());
    }

    @Transactional
    public void deleteBanner(Long id) {
        bannerRepo.findById(id).ifPresent(b ->
                auditLogService.log("Xóa banner: " + b.getBannerName()));
        bannerRepo.deleteById(id);
    }
    @Transactional
    public void deleteAccount(Long id) {
        accountRepo.findById(id).ifPresent(a ->
                auditLogService.log("Xóa tài khoản: " + a.getUsername()));
        accountRepo.deleteById(id);
    }
    // ==================== PROMOTIONS ====================
    @Transactional
    public List<Map<String, Object>> getPromotions() {
        return promoRepo.findAll().stream()
                .map(this::promotionToMap)
                .collect(Collectors.toList());
    }

    @Transactional
    public Map<String, Object> createPromotion(CreatePromotionRequest req) {
        Promotion promo = new Promotion();
        promo.setCode(req.code());
        promo.setDiscountPercent(req.discountPercent() != null ? req.discountPercent() : 0);
        promo.setQuantity(req.quantity() != null ? req.quantity() : 0);
        promo.setMinOrderAmount(req.minOrderAmount() != null ? req.minOrderAmount() : 0);
        promo.setApplyToAll(req.applyToAll() == null || req.applyToAll());
        promo.setStartDate(req.startDate() != null && !req.startDate().isBlank() ? LocalDate.parse(req.startDate()) : LocalDate.now());
        promo.setEndDate(req.endDate() != null && !req.endDate().isBlank() ? LocalDate.parse(req.endDate()) : LocalDate.now().plusYears(1));
        promo.setIsActive(true);
        promo = promoRepo.save(promo);
        syncPromotionTargets(promo, req.userIds());
        auditLogService.log("Tạo khuyến mãi: " + promo.getCode());
        return promotionToMap(promo);
    }

    @Transactional
    public Map<String, Object> updatePromotion(Long id, UpdatePromotionRequest req) {
        Promotion promo = promoRepo.findById(id).orElseThrow();
        if (req.active() != null) promo.setIsActive(req.active());
        if (req.discountPercent() != null) promo.setDiscountPercent(req.discountPercent());
        if (req.quantity() != null) promo.setQuantity(req.quantity());
        if (req.minOrderAmount() != null) promo.setMinOrderAmount(req.minOrderAmount());
        if (req.applyToAll() != null) promo.setApplyToAll(req.applyToAll());
        if (req.startDate() != null) promo.setStartDate(LocalDate.parse(req.startDate()));
        if (req.endDate() != null) promo.setEndDate(LocalDate.parse(req.endDate()));
        promoRepo.save(promo);
        syncPromotionTargets(promo, req.userIds());
        auditLogService.log("Cập nhật khuyến mãi ID " + id);
        return promotionToMap(promo);
    }

    @Transactional
    public void deletePromotion(Long id) {
        promoRepo.findById(id).ifPresent(p ->
                auditLogService.log("Xóa khuyến mãi: " + p.getCode()));
        promoRepo.deleteById(id);
    }

    // ==================== REVIEWS ====================
    public List<ReviewResponse> getReviews(Boolean active) {
        List<Review> reviews;
        if (active == null) reviews = reviewRepo.findAll();
        else if (active) reviews = reviewRepo.findByIsActiveTrue();
        else reviews = reviewRepo.findByIsActiveFalse();

        return reviews.stream()
                .filter(r -> r.getParentId() == null)
                .map(r -> new ReviewResponse(
                r.getReviewId(),
                r.getProduct() != null ? r.getProduct().getProductName() : "",
                r.getAccount() != null ? r.getAccount().getUsername() : "",
                r.getRating(),
                r.getContent(),
                r.getIsActive()
        )).collect(Collectors.toList());
    }

    @Transactional
    public Map<String, Object> replyReview(Long reviewId, Long adminId, ReplyReviewRequest req) {
        if (req.content() == null || req.content().isBlank()) {
            throw new RuntimeException("Nội dung trả lời không được để trống");
        }
        Review parent = reviewRepo.findById(reviewId).orElseThrow();
        Account admin = accountRepo.findById(adminId)
                .orElseThrow(() -> new RuntimeException("Admin not found"));

        Review reply = new Review();
        reply.setProduct(parent.getProduct());
        reply.setAccount(admin);
        reply.setContent(req.content().trim());
        reply.setRating(null);
        reply.setParentId(parent.getReviewId());
        reply.setIsActive(true);
        reply.setCreatedAt(LocalDateTime.now());
        reply = reviewRepo.save(reply);
        auditLogService.log("Trả lời đánh giá ID " + parent.getReviewId());

        return Map.of(
                "id", reply.getReviewId(),
                "parentId", parent.getReviewId(),
                "username", admin.getUsername(),
                "content", reply.getContent(),
                "createdAt", reply.getCreatedAt().toString()
        );
    }

    @Transactional
    public ReviewResponse toggleReviewActive(Long id) {
        Review r = reviewRepo.findById(id).orElseThrow();
        r.setIsActive(!r.getIsActive());
        reviewRepo.save(r);
        refreshProductRating(r.getProduct() != null ? r.getProduct().getProductId() : null);
        auditLogService.log((Boolean.TRUE.equals(r.getIsActive()) ? "Hiện" : "Ẩn") + " đánh giá ID " + id);
        return new ReviewResponse(r.getReviewId(),
                r.getProduct() != null ? r.getProduct().getProductName() : "",
                r.getAccount() != null ? r.getAccount().getUsername() : "",
                r.getRating(), r.getContent(), r.getIsActive());
    }

    @Transactional
    public void deleteReview(Long id) {
        Review r = reviewRepo.findById(id).orElseThrow();
        Long productId = r.getProduct() != null ? r.getProduct().getProductId() : null;
        auditLogService.log("Xóa đánh giá ID " + id);
        reviewRepo.delete(r);
        reviewRepo.flush();
        refreshProductRating(productId);
    }

    // ==================== NOTIFICATIONS ====================
    @Transactional
    public List<Map<String, Object>> getNotifications() {
        return notifRepo.findAllByOrderByCreatedAtDesc().stream()
                .map(this::notificationToMap)
                .collect(Collectors.toList());
    }

    @Transactional
    public Map<String, Object> sendNotification(SendNotificationRequest req) {
        String to = req.to() == null || req.to().isBlank() ? "all" : req.to().trim();
        if (req.title() == null || req.title().isBlank() || req.content() == null || req.content().isBlank()) {
            throw new RuntimeException("Thiếu tiêu đề hoặc nội dung thông báo");
        }

        if ("all".equalsIgnoreCase(to)) {
            List<Account> allUsers = accountRepo.findAll();
            for (Account user : allUsers) {
                saveNotification(user, req.title(), req.content());
            }
            messagingTemplate.convertAndSend("/noticeall/notifications", Map.of(
                    "type", "ADMIN_NOTIFICATION",
                    "to", "all",
                    "title", req.title(),
                    "content", req.content(),
                    "createdAt", LocalDateTime.now().toString()
            ));
            auditLogService.log("Gửi thông báo tới tất cả người dùng: " + req.title());
            return Map.of("status", "sent", "to", "all", "count", allUsers.size());
        } else {
            Account user = accountRepo.findByUsername(to)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            Notification notif = saveNotification(user, req.title(), req.content());
            Map<String, Object> payload = notificationToMap(notif);
            payload.put("type", "ADMIN_NOTIFICATION");
            messagingTemplate.convertAndSend("/noticeonly/user/" + user.getUsername(), payload);
            auditLogService.log("Gửi thông báo tới " + user.getUsername() + ": " + req.title());
            return Map.of("status", "sent", "to", user.getUsername(), "count", 1);
        }
    }

    // ==================== INGREDIENTS ====================
    public List<Map<String, Object>> getIngredients() {
        return ingredientRepo.findAll().stream().map(i -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", i.getIngredientId());
            map.put("name", i.getIngredientName());
            map.put("stock", i.getStockQuantity());
            map.put("unit", i.getUnit());
            map.put("active", i.getIsActive());
            return map;
        }).collect(Collectors.toList());
    }

    @Transactional
    public Map<String, Object> createIngredient(DtoRequest.CreateIngredientRequest req) {
        Ingredient ing = new Ingredient();
        ing.setIngredientName(req.name());
        ing.setStockQuantity(req.stock());
        ing.setUnit(req.unit());
        ing.setIsActive(true);
        ing = ingredientRepo.save(ing);
        auditLogService.log("Tạo nguyên liệu: " + ing.getIngredientName());
        return Map.of("id", ing.getIngredientId(), "name", ing.getIngredientName());
    }

    @Transactional
    public void deleteIngredient(Long id) {
        ingredientRepo.findById(id).ifPresent(i ->
                auditLogService.log("Xóa nguyên liệu: " + i.getIngredientName()));
        ingredientRepo.deleteById(id);
    }

    // ==================== AUDIT LOGS ====================
    public List<Map<String, Object>> getAuditLogs() {
        return auditLogRepo.findAllByOrderByCreatedAtDesc().stream().map(l -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", l.getLogId());
            map.put("account", l.getAccount() != null ? l.getAccount().getUsername() : "system");
            map.put("action", l.getAction());
            map.put("time", l.getCreatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
            return map;
        }).collect(Collectors.toList());
    }
}
