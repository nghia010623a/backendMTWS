package nghia0106.Service;

import com.fasterxml.jackson.databind.node.ObjectNode;
import nghia0106.Configuration.SecurityConfig;
import nghia0106.DTO.Request.paymentAttribute;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PostMapping;
import vn.payos.PayOS;
import vn.payos.model.v2.paymentRequests.CreatePaymentLinkRequest;
import vn.payos.model.v2.paymentRequests.CreatePaymentLinkResponse;
import vn.payos.model.v2.paymentRequests.PaymentLinkItem;
import vn.payos.model.webhooks.Webhook;
import vn.payos.model.webhooks.WebhookData;
import vn.payos.service.blocking.webhooks.WebhooksService;

@Service
public class payOsService {
    @Autowired
    private PayOS payOS;
    @Autowired
    private OrderService orderService;
    @Autowired
    private SimpMessagingTemplate messagingTemplate;
    public Object createPaymentLink(paymentAttribute data) {
        try {
            // 1. Tạo mã đơn hàng (Kiểu long)
//            long orderCode = System.currentTimeMillis();

            //tạo các item
            PaymentLinkItem item = PaymentLinkItem.builder()
                    .name("Sản phẩm test")
                    .quantity(1)
                    .price(2000L)
                    .build();

            //build data (request tới payos server để require 1 thanh toán
            CreatePaymentLinkRequest paymentData = CreatePaymentLinkRequest.builder()
                    .orderCode(data.getOrderCode())
                    .amount(data.getAmount())
                    .description("ĐH: " + data.getOrderCode())
                    .returnUrl("http://localhost:5500/nghia/successlogin.html")
                    .cancelUrl("http://localhost:5500/nghia/successlogin")
                    .item(item) // Hoặc .items(List.of(item)) tùy phiên bản SDK
                    .build();
            System.out.println(paymentData);
            //response về backend 1 thông tin thanh toán bao gồm các trường thông tin: checkoutUrl(link redirect đến payos để pay, Qrcode(String).....
            CreatePaymentLinkResponse responsePayos =  payOS.paymentRequests().create(paymentData);

            // Trả về Checkout URL để Frontend redirect
            System.out.println(responsePayos.getCheckoutUrl());
            System.out.println(responsePayos.getQrCode());
            System.out.println(responsePayos);

            return responsePayos ;

        } catch (Exception e) {
            e.printStackTrace();
            return "Error: " + e.getMessage();
        }
    }
    public ResponseEntity verifyTransaction(ObjectNode body) {
        try {
            WebhookData dataMain = payOS.webhooks().verify(body);
            long orderCode = dataMain.getOrderCode();

            System.out.println(">>> Webhook gọi tới! Đơn hàng: " + orderCode);

            orderService.confirmPayment(orderCode);
            // 2. Sau khi DB xong xuôi mới báo cho Frontend hiện Modal
            System.out.println("Đã cập nhật Database và báo WebSocket cho đơn: " + orderCode);
            messagingTemplate.convertAndSend("/noticeonly/payment/" + orderCode, "successful");

            return new ResponseEntity<>("success payment", HttpStatus.OK);
        } catch (Exception e) {
            System.err.println("Lỗi xử lý Webhook: " + e.getMessage());
            return new ResponseEntity<>("not payment", HttpStatus.BAD_REQUEST);
        }
    }
}
