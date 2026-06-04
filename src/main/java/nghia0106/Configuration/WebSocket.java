package nghia0106.Configuration;

import nghia0106.Service.ChatWebSocketHandler;
import nghia0106.Service.CryptoService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.*;
import org.springframework.web.socket.server.standard.ServletServerContainerFactoryBean;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocket implements WebSocketMessageBrokerConfigurer {

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/nghiaws")
                .setAllowedOrigins(
                        "http://localhost:5500",
                        "https://nghia010623a.github.io","https://fe-pearl-tau.vercel.app"
                )
                .setAllowedOriginPatterns("*") // Chấp nhận tất cả nguồn (rất quan trọng khi dùng Tunnel)
                .withSockJS(); // Bắt;
    }

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        registry.enableSimpleBroker("/noticeall", "/noticeonly");//server->FE
        registry.setApplicationDestinationPrefixes("/fesend");//FE->server
        registry.setUserDestinationPrefix("/user");//S gui den 1 specific user
    }
//    @Override
//    public void configureWebSocketTransport(WebSocketTransportRegistration registration) {
//        // Nâng giới hạn kích thước gói tin STOMP nhận vào: 50MB
//        registration.setMessageSizeLimit(50 * 1024 * 1024);
//
//        // Nâng giới hạn bộ đệm gửi tin STOMP: 50MB
//        registration.setSendBufferSizeLimit(50 * 1024 * 1024);
//
//        // Thời gian tối đa để gửi tin (20 giây)
//        registration.setSendTimeLimit(20 * 1000);
//    }
}
//@EnableWebSocket // CHỈ DÙNG ANNOTATION NÀY, KHÔNG DÙNG @EnableWebSocketMessageBroker
//public class WebSocket implements WebSocketConfigurer {
//
//    private final CryptoService cryptoService;
//
//    public WebSocket(CryptoService cryptoService) {
//        this.cryptoService = cryptoService;
//    }
//
//    @Override
//    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
//        // Đăng ký trực tiếp Handler thuần của bạn vào endpoint /nghiaws
//        registry.addHandler(new ChatWebSocketHandler(cryptoService), "/nghiaws")
//                .setAllowedOrigins("*");
//    }
//
//    // Nâng giới hạn băng thông đường ống Tomcat lên 50MB cho WebSocket thuần
//    @Bean
//    public ServletServerContainerFactoryBean createWebSocketContainer() {
//        ServletServerContainerFactoryBean container = new ServletServerContainerFactoryBean();
//        container.setMaxTextMessageBufferSize(50 * 1024 * 1024); // 50MB
//        container.setMaxBinaryMessageBufferSize(50 * 1024 * 1024); // 50MB
//        return container;
//    }
//}

