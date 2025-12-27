// File này đã được thay thế hoàn toàn ở bước 2.
package com.example.Social.Map.service.Server;

import com.example.Social.Map.model.Client.Users;
import com.example.Social.Map.model.Server.Notification;
import com.example.Social.Map.repository.Server.NotificationRepository;
import com.example.Social.Map.security.Emun.Notification_Type;
import com.example.Social.Map.service.Client.UsersService;
import com.example.Social.Map.utils.HmacSHA256Util;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class NotificationService {

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private UsersService usersService;
    @Autowired
    private  SimpMessagingTemplate simpMessagingTemplate;
    @Autowired
    private  HmacSHA256Util hmacSHA256Util;

    public void createNotification(Users recipient, Notification_Type type, Map<String, Object> content) {
        if (recipient == null) {
            System.err.println("Error: Recipient for notification cannot be null.");
            return;
        }

        Notification notification = new Notification();
        notification.setRecipient(recipient);
        notification.setNotificationType(type);
        notification.setContent(content);
        notification.setIsRead(false);
        Notification new_notifi = notificationRepository.save(notification);

        String Hash_Map_email = hmacSHA256Util.hash(recipient.getEmail());

        simpMessagingTemplate.convertAndSendToUser(
                Hash_Map_email,                  // Principal Name (Email)
                "/notifications",                 // Địa chỉ kênh riêng (Frontend subscribe)
                new_notifi        // Lệnh
        );

        System.out.printf("Notification created for user %d: %s at %s%n",
                recipient.getId(), type.name(), LocalDateTime.now());
    }

    public List<Notification> getNotificationsForUser(Users recipient) {
        return notificationRepository.findByRecipientOrderByCreatedAtDesc(recipient);
    }

    public long getUnreadCount(Users recipient) {
        return notificationRepository.countByRecipientAndIsReadFalse(recipient);
    }

    @Transactional
    public Optional<Notification> markAsRead(int notificationId, Users recipient) {
        Optional<Notification> notificationOpt = notificationRepository.findByNotificationIdAndRecipient(notificationId, recipient);

        if (notificationOpt.isPresent()) {
            Notification notification = notificationOpt.get();
            notification.setIsRead(true);
            notificationRepository.save(notification);
        }
        return notificationOpt;
    }

    @Transactional
    public int markAllAsRead(Users recipient) {
        List<Notification> unreadNotifications = notificationRepository.findByRecipientOrderByCreatedAtDesc(recipient)
                .stream()
                .filter(n -> !n.getIsRead())
                .toList();

        unreadNotifications.forEach(n -> n.setIsRead(true));
        notificationRepository.saveAll(unreadNotifications);

        return unreadNotifications.size();
    }

    /**
     * 1. Lấy danh sách thông báo CHƯA ĐỌC (Toàn bộ)
     */
    public List<Notification> getUnreadNotifications(Users recipient) {
        return notificationRepository.findByRecipientAndIsReadFalseOrderByCreatedAtDesc(recipient);
    }

    /**
     * 2. Lấy danh sách TẤT CẢ thông báo trong một khoảng thời gian
     */
    public List<Notification> getNotificationsByDateRange(Users recipient, LocalDateTime startDate, LocalDateTime endDate) {
        return notificationRepository.findByRecipientAndCreatedAtBetweenOrderByCreatedAtDesc(recipient, startDate, endDate);
    }

    /**
     * 3. Lấy danh sách thông báo CHƯA ĐỌC trong một khoảng thời gian
     */
    public List<Notification> getUnreadNotificationsByDateRange(Users recipient, LocalDateTime startDate, LocalDateTime endDate) {
        return notificationRepository.findByRecipientAndIsReadFalseAndCreatedAtBetweenOrderByCreatedAtDesc(recipient, startDate, endDate);
    }
}