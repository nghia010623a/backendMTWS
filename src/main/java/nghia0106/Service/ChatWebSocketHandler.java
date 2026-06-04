package nghia0106.Service;

import nghia0106.Service.CryptoService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
@Component
public class ChatWebSocketHandler extends TextWebSocketHandler {

    public static final List<WebSocketSession> sessions = new CopyOnWriteArrayList<>();
    private final CryptoService cryptoService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public ChatWebSocketHandler(CryptoService cryptoService) {
        this.cryptoService = cryptoService;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        sessions.add(session);
        System.out.println("[WEBSOCKET] Thiết bị online: " + sessions.size());
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        try {
            Map<String, String> payload = objectMapper.readValue(message.getPayload(), Map.class);
            String msgType = payload.get("type");  // "TEXT" hoặc "FILE"
            String fileName = payload.get("name");  // Tên file nếu có
            String rawData = payload.get("data");    // Nội dung chữ hoặc Base64 của file

            System.out.println("-> Tiếp nhận dữ liệu dạng: " + msgType);

            // 1. Thực hiện mã hóa RSA + AES trên Server
            String[] encryptedData = cryptoService.encryptMessage(rawData);
            String cipherText = encryptedData[0];
            String encryptedAesKey = encryptedData[1];
            String iv = encryptedData[2];

            // 2. Đóng gói toàn bộ thông số mật mã gửi về Client (Không giải mã trên server)
            Map<String, String> responseMap = new HashMap<>();
            responseMap.put("type", msgType);
            responseMap.put("name", fileName != null ? fileName : "");
            responseMap.put("cipherText", cipherText);
            responseMap.put("encryptedAesKey", encryptedAesKey);
            responseMap.put("iv", iv);


            // AES mã hóa
            byte[] cipherTextBytes = Base64.getDecoder().decode(cipherText);

            Files.write(
                    Paths.get("encrypted.bin"),
                    cipherTextBytes
            );


            System.out.println("Đã lưu file mã hóa.");



            String jsonResponse = objectMapper.writeValueAsString(responseMap);

            // 3. Phân phối gói tin bảo mật cho các client khác
            for (WebSocketSession webSocketSession : sessions) {
                if (webSocketSession.isOpen() && !webSocketSession.getId().equals(session.getId())) {
                    webSocketSession.sendMessage(new TextMessage(jsonResponse));
                }
            }
            System.out.println("-> [OK] Đã chuyển tiếp gói tin mã hóa tới các client.");

        } catch (Exception e) {
            System.err.println("[LỖI SERVER] Mã hóa thất bại: " + e.getMessage());
        }
    }

    public void broadcastToAll(Object data) {
        try {
            String jsonResponse = objectMapper.writeValueAsString(data);
            for (WebSocketSession session : sessions) {
                if (session.isOpen()) {
                    session.sendMessage(new TextMessage(jsonResponse));
                }
            }
        } catch (Exception e) {
            System.err.println("Lỗi phát thông báo hệ thống: " + e.getMessage());
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        sessions.remove(session);
    }
}