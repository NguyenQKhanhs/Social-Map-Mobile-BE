package com.example.Social.Map.utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

public class ResponseUtil {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    // Phương thức rút gọn
    public static void writeJsonResponse(HttpServletResponse response, Object data, int status) throws IOException {
        response.setStatus(status); // Tùy chọn đặt status code
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        // Ghi đối tượng DTO hoặc Wrapper object ra response
        String json = objectMapper.writeValueAsString(data);
        response.getWriter().write(json);
        response.getWriter().flush();
    }
}