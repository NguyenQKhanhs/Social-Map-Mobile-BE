// File này đã được thay thế hoàn toàn ở bước 4.
package com.example.Social.Map.controller.Server_Contro;

import com.example.Social.Map.dto.ApiResponse;
import com.example.Social.Map.dto.Server.NotificationDto;
import com.example.Social.Map.model.Client.Users;
import com.example.Social.Map.model.Server.Notification;
import com.example.Social.Map.service.Server.NotificationService;
import com.example.Social.Map.service.Client.UsersService;
import com.example.Social.Map.utils.JwtTokenUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Controller
@RequestMapping("KT_Dev/notification")
public class NotificationController {

    @Autowired
    private JwtTokenUtil jwtTokenUtil;

    @Autowired
    private UsersService usersService;

    @Autowired
    private NotificationService notificationService;

    private Users getAuthenticatedUser(String authHeader) {
        String token = jwtTokenUtil.get_token_authHeader_Bearer(authHeader);
        String email = jwtTokenUtil.extractUsername(token);
        return usersService.getUserByEmail(email);
    }


    @GetMapping("list")
    @ResponseBody
    public ResponseEntity<?> getNotifications(@RequestHeader("Authorization") String authHeader) {
        try {
            Users recipient = getAuthenticatedUser(authHeader);
            if (recipient == null) {
                return ResponseEntity.status(401).body(ApiResponse.unauthorized("User not found or token invalid"));
            }

            List<Notification> notifications = notificationService.getNotificationsForUser(recipient);

            List<NotificationDto> dtos = notifications.stream()
                    .map(NotificationDto::fromEntity)
                    .collect(Collectors.toList());

            ApiResponse<List<NotificationDto>> apiResponse = ApiResponse.success(dtos, "Notifications retrieved successfully");
            return ResponseEntity.status(apiResponse.getStatus()).body(apiResponse);

        } catch (Exception e) {
            return ResponseEntity.status(500).body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("unread/count")
    @ResponseBody
    public ResponseEntity<?> getUnreadCount(@RequestHeader("Authorization") String authHeader) {
        try {
            Users recipient = getAuthenticatedUser(authHeader);
            if (recipient == null) {
                return ResponseEntity.status(401).body(ApiResponse.unauthorized("User not found or token invalid"));
            }

            long count = notificationService.getUnreadCount(recipient);

            ApiResponse<Long> apiResponse = ApiResponse.success(count, "Unread count retrieved successfully");
            return ResponseEntity.status(apiResponse.getStatus()).body(apiResponse);

        } catch (Exception e) {
            return ResponseEntity.status(500).body(ApiResponse.error(e.getMessage()));
        }
    }

    @PatchMapping("read/{id}")
    @ResponseBody
    public ResponseEntity<?> markNotificationAsRead(@RequestHeader("Authorization") String authHeader,
                                                    @PathVariable("id") int notificationId) {
        try {
            Users recipient = getAuthenticatedUser(authHeader);
            if (recipient == null) {
                return ResponseEntity.status(401).body(ApiResponse.unauthorized("User not found or token invalid"));
            }

            Optional<Notification> updatedNotification = notificationService.markAsRead(notificationId, recipient);

            if (updatedNotification.isPresent()) {
                NotificationDto dto = NotificationDto.fromEntity(updatedNotification.get());
                ApiResponse<NotificationDto> apiResponse = ApiResponse.success(dto, "Notification marked as read");
                return ResponseEntity.status(apiResponse.getStatus()).body(apiResponse);
            } else {
                return ResponseEntity.status(404).body(ApiResponse.notFound("Notification not found or access denied"));
            }

        } catch (Exception e) {
            return ResponseEntity.status(500).body(ApiResponse.error(e.getMessage()));
        }
    }

    @PatchMapping("read-all")
    @ResponseBody
    public ResponseEntity<?> markAllNotificationsAsRead(@RequestHeader("Authorization") String authHeader) {
        try {
            Users recipient = getAuthenticatedUser(authHeader);
            if (recipient == null) {
                return ResponseEntity.status(401).body(ApiResponse.unauthorized("User not found or token invalid"));
            }

            int count = notificationService.markAllAsRead(recipient);

            ApiResponse<Integer> apiResponse = ApiResponse.success(count, String.format("Successfully marked %d notifications as read", count));
            return ResponseEntity.status(apiResponse.getStatus()).body(apiResponse);

        } catch (Exception e) {
            return ResponseEntity.status(500).body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 1. GET /KT_Dev/notification/unread/list
     * Lấy danh sách tất cả thông báo CHƯA ĐỌC
     */
    @GetMapping("unread/list")
    @ResponseBody
    public ResponseEntity<?> getUnreadNotifications(@RequestHeader("Authorization") String authHeader) {
        try {
            Users recipient = getAuthenticatedUser(authHeader);
            if (recipient == null) {
                return ResponseEntity.status(401).body(ApiResponse.unauthorized("User not found or token invalid"));
            }

            List<Notification> notifications = notificationService.getUnreadNotifications(recipient);
            List<NotificationDto> dtos = convertToDto(notifications);

            ApiResponse<List<NotificationDto>> apiResponse = ApiResponse.success(dtos, "Unread notifications retrieved successfully");
            return ResponseEntity.status(apiResponse.getStatus()).body(apiResponse);

        } catch (Exception e) {
            return ResponseEntity.status(500).body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 2. GET /KT_Dev/notification/list/by-date?startDate=...&endDate=...
     * Lấy danh sách TẤT CẢ thông báo theo khoảng thời gian
     */
    @GetMapping("list/by-date")
    @ResponseBody
    public ResponseEntity<?> getNotificationsByDateRange(
            @RequestHeader("Authorization") String authHeader,
            @RequestParam("startDate") String startDateStr,
            @RequestParam("endDate") String endDateStr) {
        try {
            Users recipient = getAuthenticatedUser(authHeader);
            if (recipient == null) {
                return ResponseEntity.status(401).body(ApiResponse.unauthorized("User not found or token invalid"));
            }

            // Chuyển đổi chuỗi ngày (format yyyy-MM-dd) thành LocalDateTime
            LocalDateTime startDate = LocalDate.parse(startDateStr).atStartOfDay();
            // Lấy cuối ngày cho endDate để bao gồm cả ngày đó
            LocalDateTime endDate = LocalDate.parse(endDateStr).atTime(23, 59, 59, 999999999);

            List<Notification> notifications = notificationService.getNotificationsByDateRange(recipient, startDate, endDate);
            List<NotificationDto> dtos = convertToDto(notifications);

            ApiResponse<List<NotificationDto>> apiResponse = ApiResponse.success(dtos, "Notifications by date range retrieved successfully");
            return ResponseEntity.status(apiResponse.getStatus()).body(apiResponse);

        } catch (DateTimeParseException e) {
            return ResponseEntity.status(400).body(ApiResponse.error("Invalid date format. Please use yyyy-MM-dd."));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 3. GET /KT_Dev/notification/unread/by-date?startDate=...&endDate=...
     * Lấy danh sách thông báo CHƯA ĐỌC theo khoảng thời gian
     */
    @GetMapping("unread/by-date")
    @ResponseBody
    public ResponseEntity<?> getUnreadNotificationsByDateRange(
            @RequestHeader("Authorization") String authHeader,
            @RequestParam("startDate") String startDateStr,
            @RequestParam("endDate") String endDateStr) {
        try {
            Users recipient = getAuthenticatedUser(authHeader);
            if (recipient == null) {
                return ResponseEntity.status(401).body(ApiResponse.unauthorized("User not found or token invalid"));
            }

            // Chuyển đổi chuỗi ngày (format yyyy-MM-dd) thành LocalDateTime
            LocalDateTime startDate = LocalDate.parse(startDateStr).atStartOfDay();
            LocalDateTime endDate = LocalDate.parse(endDateStr).atTime(23, 59, 59, 999999999);

            List<Notification> notifications = notificationService.getUnreadNotificationsByDateRange(recipient, startDate, endDate);
            List<NotificationDto> dtos = convertToDto(notifications);

            ApiResponse<List<NotificationDto>> apiResponse = ApiResponse.success(dtos, "Unread notifications by date range retrieved successfully");
            return ResponseEntity.status(apiResponse.getStatus()).body(apiResponse);

        } catch (DateTimeParseException e) {
            return ResponseEntity.status(400).body(ApiResponse.error("Invalid date format. Please use yyyy-MM-dd."));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(ApiResponse.error(e.getMessage()));
        }
    }
    // Helper method to convert List<Notification> to List<NotificationDto>
    private List<NotificationDto> convertToDto(List<Notification> notifications) {
        return notifications.stream()
                .map(NotificationDto::fromEntity)
                .collect(Collectors.toList());
    }
}