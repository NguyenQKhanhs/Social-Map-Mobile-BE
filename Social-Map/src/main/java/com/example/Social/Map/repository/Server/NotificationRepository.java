package com.example.Social.Map.repository.Server;

import com.example.Social.Map.model.Client.Users;
import com.example.Social.Map.model.Server.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
// Sửa lỗi: Repository phải chứa Entity Notification, không phải Users
public interface NotificationRepository extends JpaRepository<Notification, Integer> {

    // Lấy tất cả thông báo cho một người dùng, sắp xếp theo thời gian tạo mới nhất
    List<Notification> findByRecipientOrderByCreatedAtDesc(Users recipient);

    // Đếm số lượng thông báo chưa đọc cho một người dùng
    long countByRecipientAndIsReadFalse(Users recipient);

    // Tìm thông báo theo ID và người nhận (đảm bảo người dùng chỉ thao tác trên thông báo của mình)
    Optional<Notification> findByNotificationIdAndRecipient(int notificationId, Users recipient);

    // 1. Lấy danh sách thông báo CHƯA ĐỌC, sắp xếp theo thời gian mới nhất
    List<Notification> findByRecipientAndIsReadFalseOrderByCreatedAtDesc(Users recipient);

    // 2. Lấy danh sách TẤT CẢ thông báo trong khoảng thời gian, sắp xếp theo thời gian mới nhất
    List<Notification> findByRecipientAndCreatedAtBetweenOrderByCreatedAtDesc(Users recipient, LocalDateTime startDate, LocalDateTime endDate);

    // 3. Lấy danh sách thông báo CHƯA ĐỌC trong khoảng thời gian, sắp xếp theo thời gian mới nhất
    List<Notification> findByRecipientAndIsReadFalseAndCreatedAtBetweenOrderByCreatedAtDesc(Users recipient, LocalDateTime startDate, LocalDateTime endDate);
}