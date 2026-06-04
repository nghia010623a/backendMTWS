package nghia0106.Controller;

import nghia0106.Service.CryptoService;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;
import java.util.Map;

@Controller
public class ChatController {

    private final CryptoService cryptoService;

    public ChatController(CryptoService cryptoService) {
        this.cryptoService = cryptoService;
    }

    @MessageMapping("/chat")
    @SendTo("/noticeall/messages")
    public Map<String, String> handleMessage(Map<String, String> payload) throws Exception {
        String plainText = payload.get("text");

        // Mã hóa rồi gửi ciphertext xuống FE, KHÔNG giải mã nữa
        String[] encrypted = cryptoService.encryptMessage(plainText);

        return Map.of(
                "cipherText", encrypted[0],
                "encryptedAesKey", encrypted[1],
                "iv", encrypted[2]
        );
    }
}