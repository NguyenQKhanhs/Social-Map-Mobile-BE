package com.example.Social.Map.config;

import com.example.Social.Map.service.Client.UsersService;
import com.example.Social.Map.utils.HmacSHA256Util;
import com.example.Social.Map.utils.JwtTokenUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Component
public class OAuth2AuthenticationSuccessHandler
        extends SimpleUrlAuthenticationSuccessHandler {

    private final JwtTokenUtil jwtTokenUtil;
    private final SimpMessagingTemplate simpMessagingTemplate;
    private final UsersService usersService;
    private final HmacSHA256Util hmacSHA256Util;

    // 🔥 Deep link Mobile
    private static final String MOBILE_REDIRECT = "mobile://oauth-redirect";

    // 🔥 WebSocket WSS
    private static final String SOCKET_URL =
            "wss://indefatigable-tannaitic-melody.ngrok-free.dev/ws-connect";

    @Autowired
    public OAuth2AuthenticationSuccessHandler(
            JwtTokenUtil jwtTokenUtil,
            SimpMessagingTemplate simpMessagingTemplate,
            UsersService usersService,
            HmacSHA256Util hmacSHA256Util
    ) {
        this.jwtTokenUtil = jwtTokenUtil;
        this.simpMessagingTemplate = simpMessagingTemplate;
        this.usersService = usersService;
        this.hmacSHA256Util = hmacSHA256Util;
    }

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication
    ) throws IOException {

        OAuth2User oauth2User = (OAuth2User) authentication.getPrincipal();
        String email = oauth2User.getAttribute("email");

        if (email == null) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Email not found");
            return;
        }

        // ✅ 1. FIND OR CREATE USER (QUAN TRỌNG)
        usersService.findOrCreateByGoogle(oauth2User);

        // ✅ 2. Hash email cho websocket
        String hashedEmail = hmacSHA256Util.hash(email);

        // 🔔 Force logout session cũ
        simpMessagingTemplate.convertAndSendToUser(
                hashedEmail,
                "/forceLogout",
                "LOGOUT_FORCE_NEW_LOGIN"
        );

        // 🔐 3. Generate JWT
        String token = jwtTokenUtil.generateToken(email);

        // 🚀 4. Redirect về mobile
        String redirectUrl =
                MOBILE_REDIRECT
                        + "?token=" + URLEncoder.encode(token, StandardCharsets.UTF_8)
                        + "&socket_user_id=" + URLEncoder.encode(hashedEmail, StandardCharsets.UTF_8)
                        + "&socket_sv=" + URLEncoder.encode(SOCKET_URL, StandardCharsets.UTF_8);

        System.out.println("✅ OAUTH REDIRECT → " + redirectUrl);

        getRedirectStrategy().sendRedirect(request, response, redirectUrl);
        clearAuthenticationAttributes(request);
    }
}
