package com.example.Social.Map.config;

import com.example.Social.Map.dto.ApiResponse;
import com.example.Social.Map.model.Client.Users;
import com.example.Social.Map.service.Client.UsersService;
import com.example.Social.Map.utils.JwtTokenUtil;
import java.io.IOException;

import com.example.Social.Map.utils.ResponseUtil;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.security.SignatureException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.util.List;


@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtTokenUtil jwtTokenUtil;
    @Autowired
    private UsersService usersService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");
        String token = null;
        String email = null;

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            token = authHeader.replace("Bearer ", "");

            try {
                // 1. Trích xuất email VÀ thực hiện Validation ngầm
                // (JwtTokenUtil thường throw Exception nếu token hết hạn/sai chữ ký)
                email = jwtTokenUtil.extractUsername(token);

                // 2. Nếu token hợp lệ và email được trích xuất
                if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {

                    Users user = usersService.getUserByEmail(email);

                    // 3. Validation cuối cùng (kiểm tra user tồn tại và các điều kiện khác)
                    if (user != null && jwtTokenUtil.validateToken(token, email)) {

                        UsernamePasswordAuthenticationToken authToken =
                                new UsernamePasswordAuthenticationToken(
                                        user,
                                        null,
                                        List.of(new SimpleGrantedAuthority(user.getRole()))
                                );

                        authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                        SecurityContextHolder.getContext().setAuthentication(authToken);
                    }
                }

            } catch (ExpiredJwtException ex) {
                // 💡 BẮT LỖI 1: Token hết hạn
//                logger.error("JWT Expired: {}", ex.getMessage());
                ResponseUtil.writeJsonResponse(
                        response,
                        ApiResponse.unauthorized("Token đã hết hạn. Vui lòng đăng nhập lại."), // ✅ Sử dụng ApiResponse.unauthorized
                        HttpServletResponse.SC_UNAUTHORIZED
                );
                return; // Dừng filter chain

            } catch (SignatureException ex) {
                // 💡 BẮT LỖI 2: Chữ ký không hợp lệ (token bị giả mạo)
//                logger.error("Invalid JWT Signature: {}", ex.getMessage());
                ResponseUtil.writeJsonResponse(
                        response,
                        ApiResponse.unauthorized("Token không hợp lệ. Chữ ký bị sai hoặc giả mạo."), // ✅ Sửa thành ResponseUtil
                        HttpServletResponse.SC_UNAUTHORIZED
                );
                return; // Dừng filter chain

            } catch (Exception ex) {
                // 💡 BẮT LỖI 3: Các lỗi JWT khác (VD: Malformed, Unsupported, ...)
//                logger.error("JWT Authentication Error: {}", ex.getMessage());
                ResponseUtil.writeJsonResponse(
                        response,
                        ApiResponse.unauthorized("Xác thực JWT thất bại: " + ex.getMessage()), // ✅ Sửa thành ResponseUtil
                        HttpServletResponse.SC_UNAUTHORIZED
                );
                return; // Dừng filter chain
            }
        }

        // Nếu mọi thứ hợp lệ (hoặc không có token), cho request đi tiếp
        chain.doFilter(request, response);
    }

}
