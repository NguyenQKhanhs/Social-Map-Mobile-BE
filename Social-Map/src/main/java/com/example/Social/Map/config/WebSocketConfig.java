package com.example.Social.Map.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer; // <-- Import này

@Configuration
@EnableWebSocketMessageBroker
// Lỗi sẽ biến mất khi bạn thêm dòng này:
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Override // <--- Bây giờ là hợp lệ
    public void configureMessageBroker(MessageBrokerRegistry config) {
        // Cấu hình broker (nơi chứa các tin nhắn mà client đăng ký nhận)
        config.enableSimpleBroker("/topic", "/user");
        // Cấu hình tiền tố cho các tin nhắn ứng dụng gửi đến server
        config.setApplicationDestinationPrefixes("/app");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        // Cấu hình endpoint kết nối WebSocket
        registry.addEndpoint("/ws-connect")
                // 💥 BẮT BUỘC: Cho phép truy cập từ nguồn frontend của bạn 💥
                // Nếu bạn cần cho phép nhiều nguồn, bạn có thể thêm:
                // .setAllowedOriginPatterns("http://localhost:5173", "https://yourdomain.com")
                .setAllowedOriginPatterns("http://localhost:5173")
                .withSockJS();
    }
}