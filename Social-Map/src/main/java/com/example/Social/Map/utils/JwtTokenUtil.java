package com.example.Social.Map.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.util.function.Function;
import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Component
// Tiện ích để tạo và xử lý JWT
public class JwtTokenUtil {

    // Khóa bí mật (nên đặt trong application.properties)
    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private Long expiration; // Thời gian hết hạn tính bằng mili giây

    // Hàm tạo JWT
    public String generateToken(String username) {
        Map<String, Object> claims = new HashMap<>();
        return createToken(claims, username);
    }

    public String get_token_authHeader_Bearer(String authHeader) {
        return authHeader.replace("Bearer ", "");
    }


    private String createToken(Map<String, Object> claims, String username) {
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(username)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    private Key getSigningKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secret);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    // --- Các Hàm Giải Mã và Trích Xuất (Mới) ---

    /**
     * Trích xuất username (subject) từ token.
     */
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    /**
     * Trích xuất ngày hết hạn từ token.
     */
    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    /**
     * Hàm tổng quát để trích xuất một claim cụ thể.
     */
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = getAllClaimsFromToken(token);
        return claimsResolver.apply(claims);
    }

    /**
     * Lấy tất cả các claims từ token sau khi giải mã.
     */
    private Claims getAllClaimsFromToken(String token) {
        return Jwts
                .parserBuilder()
                .setSigningKey(getSigningKey()) // Sử dụng cùng khóa bí mật để xác thực
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    /**
     * Kiểm tra xem token đã hết hạn chưa.
     */
    public Boolean isTokenExpired(String token) {
        final Date expiration = extractExpiration(token);
        return expiration.before(new Date());
    }


    /**
     * Kiểm tra tính hợp lệ chung của token (bao gồm cả hết hạn).
     * NOTE: Tùy theo nhu cầu, hàm này có thể cần thêm tham số UserDetails
     * để kiểm tra username và các thông tin khác.
     */
    public Boolean validateToken(String token, String username) {
        final String extractedUsername = extractUsername(token);
        return (extractedUsername.equals(username) && !isTokenExpired(token));
    }
    // --- Kết thúc Các Hàm Giải Mã và Trích Xuất ---
}