package nghia0106.Controller;

import com.fasterxml.jackson.databind.node.ObjectNode;
import nghia0106.DTO.Request.paymentAttribute;
import nghia0106.Service.payOsService;
import nghia0106.Service.userService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.payos.PayOS;
import vn.payos.model.v2.paymentRequests.CreatePaymentLinkRequest;
import vn.payos.model.v2.paymentRequests.CreatePaymentLinkResponse;
import vn.payos.model.v2.paymentRequests.PaymentLinkItem;
import java.util.Collections;

@RestController
@RequestMapping("/api/payment")
class PaymentController {

    @Autowired
    private PayOS payOS;

    @PostMapping("/createQrCode")
    public Object createPaymentLink(@RequestBody paymentAttribute data) {
       return payOsService.createPaymentLink(data);
    }
    @Autowired
    payOsService payOsService;
    @PostMapping("/webhook")
    public ResponseEntity verifyTransaction(@RequestBody ObjectNode body)
    {
        return payOsService.verifyTransaction(body);
    }
}