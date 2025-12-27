package com.example.Social.Map.config;

import com.example.Social.Map.utils.JwtTokenUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessageType;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

@Component
public class WebSocketAuthChannelInterceptor implements ChannelInterceptor {

    private final JwtTokenUtil jwtTokenUtil;

    @Autowired
    public WebSocketAuthChannelInterceptor(JwtTokenUtil jwtTokenUtil) {
        this.jwtTokenUtil = jwtTokenUtil;
    }

//    @Override
//    public Message<?> preSend(Message<?> message, MessageChannel channel) {
//        SimpMessageHeaderAccessor accessor = SimpMessageHeaderAccessor.wrap(message);
//
//        // Chỉ xử lý tin nhắn CONNECT (kết nối ban đầu)
//        if (SimpMessageType.CONNECT.equals(accessor.getMessageType())) {
//
//            // 1. Lấy JWT từ header "token" trong handshake
//            String jwt = accessor.getFirstNativeHeader("token");
//
//            if (jwt != null && !jwt.isEmpty()) {
//
//
//                try {
//                    // 2. Lấy username (email) từ JWT
//                    String email = jwtTokenUtil.extractUsername(jwt);
//
//                    // 3. Kiểm tra và xác thực token
//                    // Chỉ cần xác thực token hợp lệ và email không null
//                    if (email != null && jwtTokenUtil.validateToken(jwt, email)) {
//
//                        // 4. Tạo Principal chỉ với EMAIL (String) và KHÔNG CÓ Authorities
//                        // Spring Security sẽ coi email là Principal (tên người dùng)
//                        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
//                                email,                  // Principal: String (Email)
//                                null,                   // Credentials: null
//                                Collections.emptyList() // Authorities: Danh sách rỗng
//                        );
//
//                        // 5. Thiết lập Principal vào header tin nhắn
//                        // Đây là bước quan trọng nhất để SimpMessagingTemplate.convertAndSendToUser() hoạt động
//                        accessor.setUser(authentication);
//                        System.out.println("WebSocket Connected and Authenticated for user: " + email);
//
//                        // ❗ KHÔNG cần thiết lập SecurityContextHolder.getContext().setAuthentication(authentication);
//                        // cho WebSocket session, chỉ cần đặt Principal vào accessor.
//                    }
//                } catch (Exception e) {
//                    // Log lỗi nếu JWT không hợp lệ
//                    System.err.println("JWT authentication failed for WebSocket: " + e.getMessage());
//                    // 🚨 Tùy chọn: trả về null để từ chối kết nối nếu JWT lỗi
//                    // return null;
//                }
//            } else {
//                System.out.println("No JWT 'token' header found in WebSocket CONNECT message. Connection allowed/denied based on SecurityConfig.");
//                // 🚨 Tùy chọn: trả về null để từ chối các kết nối không có token
//                // return null;
//            }
//        }
//        return message;
//    }
//


    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        SimpMessageHeaderAccessor accessor = SimpMessageHeaderAccessor.wrap(message);

        // Chỉ xử lý tin nhắn CONNECT (kết nối ban đầu)
        if (SimpMessageType.CONNECT.equals(accessor.getMessageType())) {
            System.out.println("Đã gửi kết nối socket");
            // 1. Lấy JWT từ header "token" trong handshake
            String jwt = accessor.getFirstNativeHeader("token");

            if (jwt != null && !jwt.isEmpty()) {

                try {
                    // 2. Lấy username (email) từ JWT
                    String email = jwtTokenUtil.extractUsername(jwt);
                    System.out.println("socketguiLai" +email);
                    // 3. Kiểm tra và xác thực token
                    // Chỉ cần xác thực token hợp lệ và email không null
                    if (email != null && jwtTokenUtil.validateToken(jwt, email)) {
                        // 4. Tạo Principal và thiết lập thành công
                        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                                email, null, Collections.emptyList()
                        );
                        accessor.setUser(authentication);
                        System.out.println("WebSocket Connected and Authenticated for user: " + email);
                    } else {
                        // 🚨 JWT không hợp lệ hoặc không thể xác thực (ví dụ: hết hạn)
                        System.err.println("JWT authentication failed for WebSocket: Invalid or expired token.");
                        return null; // <-- BUỘC TỪ CHỐI KẾT NỐI
                    }
                } catch (Exception e) {
                    // Log lỗi nếu JWT không hợp lệ (ví dụ: không thể parse)
                    System.err.println("JWT authentication failed for WebSocket: " + e.getMessage());
                    return null; // <-- BUỘC TỪ CHỐI KẾT NỐI
                }
            } else {
                // 🚨 KHÔNG CÓ JWT, TỪ CHỐI KẾT NỐI
                System.out.println("No JWT 'token' header found in WebSocket CONNECT message. Connection denied.");
                return null; // <-- BUỘC TỪ CHỐI KẾT NỐI
            }
        }
        return message; // Cho phép các tin nhắn khác (SUBSCRIBE, SEND, DISCONNECT) đi qua
    }





}