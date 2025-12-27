package com.example.Social.Map.model.Server;

import com.example.Social.Map.model.Client.Users;
import com.example.Social.Map.security.Emun.Notification_Type;
import com.example.Social.Map.utils.JsonConverter;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.Map;

@Getter
@Setter
@Entity
@Table(name = "notification")
public class Notification {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "notification_id")
    private int notificationId;

    // Khóa ngoại đến User nhận thông báo (recipient_id)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recipient_id", nullable = false) // Bắt buộc phải có người nhận
    private Users recipient;


    @Column(name = "notification_type", nullable = false)
    @Enumerated(EnumType.STRING)
    private Notification_Type notificationType;

    @Column(name = "content", columnDefinition = "TEXT", nullable = false)
    @Convert(converter = JsonConverter.class)
    private Map<String, Object> content;

    @Column(name = "is_read", columnDefinition = "boolean default false")
    private Boolean isRead = false;

    @CreationTimestamp // Tự động tạo timestamp khi entity được lưu
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;


}
