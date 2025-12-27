package com.example.Social.Map.dto;

import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data // Gồm @Getter, @Setter, @ToString, @EqualsAndHashCode
@AllArgsConstructor
@NoArgsConstructor
public class ApiResponse<T> { // Sử dụng Generic <T> cho Data
    private int status;       // Mã HTTP status (ví dụ: 200, 201)
    private String message;   // Thông báo (ví dụ: "Login successful")
    private T data;           // Dữ liệu thực tế (ví dụ: Login_successful_DTO)

    // ✅ 1. Phương thức thành công (Thành công - 200 OK)
    public static <T> ApiResponse<T> success(T data, String message) {
        // Sử dụng null cho message nếu không cần
        return new ApiResponse<>(HttpServletResponse.SC_OK, message, data);
    }

    // ✅ 2. Phương thức thất bại (Lỗi Business Logic - 400 Bad Request)
    public static <T> ApiResponse<T> badRequest(String message) {
        // Thường không trả về data khi lỗi
        return new ApiResponse<>(HttpServletResponse.SC_BAD_REQUEST, message, null);
    }

    // ✅ 3. Phương thức không tìm thấy (Lỗi tài nguyên không tồn tại - 404 Not Found)
    public static <T> ApiResponse<T> notFound(String message) {
        return new ApiResponse<>(HttpServletResponse.SC_NOT_FOUND, message, null);
    }

    // ✅ 4. Phương thức lỗi xác thực/truy cập (401 Unauthorized/403 Forbidden)
    // Thường dùng cho Security: Access denied, Token hết hạn, v.v.
    public static <T> ApiResponse<T> unauthorized(String message) {
        return new ApiResponse<>(HttpServletResponse.SC_UNAUTHORIZED, message, null);
    }

    // ✅ 5. Phương thức lỗi Server (Lỗi hệ thống - 500 Internal Server Error)
    public static <T> ApiResponse<T> internalError(String message) {
        return new ApiResponse<>(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, message, null);
    }
    // ✅ 6. Phương thức lỗi Xung đột (Lỗi xung đột trạng thái - 409 Conflict)
    // Thường dùng khi cố gắng tạo/cập nhật tài nguyên đã tồn tại hoặc vi phạm ràng buộc
    public static <T> ApiResponse<T> conflict(String message) {
        return new ApiResponse<>(HttpServletResponse.SC_CONFLICT, message, null);
    }
    // ✅ 7. Phương thức thành công tạo mới (Tạo tài nguyên thành công - 201 Created)
    public static <T> ApiResponse<T> created(T data, String message) {
        return new ApiResponse<>(HttpServletResponse.SC_CREATED, message, data);

    }
    public static <T> ApiResponse<T> error(String message) {
        return new ApiResponse<>(422, message, null);
    }
}