package com.example.Social.Map.dto.Server;

import com.example.Social.Map.model.Server.Notification;
import com.example.Social.Map.security.Emun.Notification_Type;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NotificationDto {
    private int id;
    private Notification_Type type;
    private Map<String, Object> content;
    private Boolean isRead;
    private LocalDateTime createdAt;

    // Static factory method to convert Entity to DTO
    public static NotificationDto fromEntity(Notification notification) {
        return new NotificationDto(
                notification.getNotificationId(),
                notification.getNotificationType(),
                notification.getContent(),
                notification.getIsRead(),
                notification.getCreatedAt()
        );
    }
}

