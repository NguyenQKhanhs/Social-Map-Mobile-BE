package com.example.Social.Map.config;


import com.example.Social.Map.dto.ApiResponse;
import com.example.Social.Map.dto.Login_successful_DTO;
import com.example.Social.Map.model.Client.Users;
import com.example.Social.Map.utils.JwtTokenUtil;
import com.example.Social.Map.utils.ResponseUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import java.io.IOException;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

@Component
public class CustomAuthenticationSuccessHandler implements AuthenticationSuccessHandler {

    @Autowired
    private JwtTokenUtil jwtTokenUtil;
    private final String SOCKET_URL = "ws://localhost:1234/ws-connect";


    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {
        OAuth2User oauth2User = (OAuth2User) authentication.getPrincipal();
        String email = oauth2User.getAttribute("email"); // Lấy email từ Google

        String token = jwtTokenUtil.generateToken(email);

        Login_successful_DTO dto = new Login_successful_DTO(token, SOCKET_URL);

        ApiResponse<Login_successful_DTO> apiResponse = ApiResponse.success(
                dto,
                "Successful login via google."
        );

        ResponseUtil.writeJsonResponse(
                response,
                apiResponse,
                HttpServletResponse.SC_OK // Status code có thể được lấy từ ApiResponse.status nếu muốn
        );

    }

}
