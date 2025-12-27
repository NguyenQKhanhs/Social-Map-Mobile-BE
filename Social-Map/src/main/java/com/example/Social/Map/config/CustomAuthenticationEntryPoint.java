package com.example.Social.Map.config;

import com.example.Social.Map.dto.ApiResponse;
import com.example.Social.Map.utils.ResponseUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class CustomAuthenticationEntryPoint implements AuthenticationEntryPoint {
    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException authException) throws IOException, ServletException {
        ResponseUtil.writeJsonResponse(
                response,
                ApiResponse.unauthorized("Xác thực thất bại. Token bị thiếu hoặc không hợp lệ dcm."),
                HttpServletResponse.SC_UNAUTHORIZED // Mã 401
        );
    }
}