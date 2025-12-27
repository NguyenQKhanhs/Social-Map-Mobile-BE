package com.example.Social.Map.controller.User_Contro;


import com.example.Social.Map.dto.ApiResponse;
import com.example.Social.Map.dto.User.FriendshipDTO;
import com.example.Social.Map.model.Client.Friendship;
import com.example.Social.Map.model.Client.Users;
import com.example.Social.Map.security.Emun.Friend_Status;
import com.example.Social.Map.security.Emun.Notification_Type;
import com.example.Social.Map.service.Client.FriendshipService;
import com.example.Social.Map.service.Client.UsersService;
import com.example.Social.Map.service.Server.NotificationService;
import com.example.Social.Map.utils.JwtTokenUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequestMapping("KT_Dev/friend")
public class Friendship_Controller {
    @Autowired
    private JwtTokenUtil jwtTokenUtil;

    @Autowired
    private FriendshipService friendshipService;
    @Autowired
    private UsersService usersService; // Cần UsersService để lấy thông tin Users

    @Autowired
    private NotificationService notificationService;


    private Users getCurrentUser(String authHeader) {
        String token = jwtTokenUtil.get_token_authHeader_Bearer(authHeader);
        String email = jwtTokenUtil.extractUsername(token);
        return usersService.getUserByEmail(email);
    }

    /**
     * API để gửi yêu cầu kết bạn
     * @param authHeader Token của người gửi (tôi)
     * @param friend_id ID của người nhận yêu cầu
     */
    @PostMapping("/add/{friend_id}")
    @ResponseBody
    public ResponseEntity<?> sendFriendRequest(@RequestHeader("Authorization") String authHeader,
                                               @PathVariable("friend_id") int friend_id) {
        try {
            Users myUser = getCurrentUser(authHeader);
            if (myUser == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ApiResponse.unauthorized("Unauthorized access"));
            }

            // 1. Kiểm tra không tự kết bạn với chính mình
            if (myUser.getId() == friend_id) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiResponse.badRequest("Cannot add yourself as a friend"));
            }

            // 2. Kiểm tra xem người nhận có tồn tại không
            Users friendUser = usersService.getUserById(friend_id);
            if (friendUser == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponse.notFound("Friend not found"));
            }

            // 3. Kiểm tra trạng thái kết bạn hiện tại
            Friendship existingFriendship = friendshipService.Check_Friend(friend_id, myUser.getId());

            if (existingFriendship != null) {
                if (existingFriendship.getStatus() == Friend_Status.Accepted) {
                    return ResponseEntity.status(HttpStatus.CONFLICT).body(ApiResponse.conflict("Already friends"));
                }
                if (existingFriendship.getStatus() == Friend_Status.Waiting) {
                    // Xác định ai là người gửi yêu cầu ban đầu để đưa ra thông báo phù hợp
                    String message = (existingFriendship.getUser().getId() == myUser.getId()) ?
                            "Friend request already sent and is pending" :
                            "Pending request from the other user, please check invitations";
                    return ResponseEntity.status(HttpStatus.CONFLICT).body(ApiResponse.conflict(message));
                }
                // Trường hợp đã hủy/từ chối, tạo lại yêu cầu mới
            }

            // 4. Gửi yêu cầu kết bạn mới (hoặc cập nhật nếu đã từng tồn tại)
            // Lấy từ Service method
            Friendship newRequest = friendshipService.sendFriendRequest(myUser, friendUser);

            ApiResponse<FriendshipDTO> apiResponse = ApiResponse.created(new FriendshipDTO(newRequest), "Friend request sent successfully");

            ///tạo thông báo gửi lời mời kết bạn
            Map<String, Object> content = Map.of(
                    "message","Bạn đã nhận được lời mời kết bạn từ "+myUser.getUsername(),
                    "sender id" , myUser.getId()
            );
            notificationService.createNotification(friendUser, Notification_Type.FRIEND_REQUEST,content);


            return ResponseEntity.status(apiResponse.getStatus()).body(apiResponse);

        } catch (Exception e) {
            System.err.println("Error sending friend request: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ApiResponse.badRequest("Internal Server Error"));
        }
    }

    /**
     * API để chấp nhận yêu cầu kết bạn
     * @param authHeader Token của người nhận (tôi)
     * @param sender_id ID của người gửi yêu cầu kết bạn
     */
    @PatchMapping("/accept/{sender_id}")
    @ResponseBody
    public ResponseEntity<?> acceptFriendRequest(@RequestHeader("Authorization") String authHeader,
                                                 @PathVariable("sender_id") int sender_id) {
        try {
            Users myUser = getCurrentUser(authHeader);
            if (myUser == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ApiResponse.unauthorized("Unauthorized access"));
            }

            // 1. Kiểm tra sự tồn tại của yêu cầu và tôi phải là người nhận (friend)
            Friendship friendship = friendshipService.Check_Friend(sender_id, myUser.getId());

            if (friendship == null || friendship.getStatus() != Friend_Status.Waiting) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponse.notFound("No pending friend request found from this user"));
            }

            // Đảm bảo tôi là người nhận yêu cầu (friend)
            if (friendship.getFriend().getId() != myUser.getId()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiResponse.badRequest("You are not the recipient of this request"));
            }

            // 2. Cập nhật trạng thái thành Accepted
            friendship.setStatus(Friend_Status.Accepted);
            Friendship updatedFriendship = friendshipService.update_Friendship(friendship);

            ApiResponse<FriendshipDTO> apiResponse = ApiResponse.success(new FriendshipDTO(updatedFriendship), "Friend request accepted successfully");


            ///tạo thông báo gửi lời mời kết bạn
            Map<String, Object> content = Map.of(
                    "message",myUser.getUsername()+" Đã chấp nhân lời mời kết bạn từ bạn ",
                    "sender id" , myUser.getId()
            );

            Users user_send=  usersService.getUserById(friendship.getUser().getId());
            notificationService.createNotification(user_send, Notification_Type.FRIEND_ACCEPTED,content);

            return ResponseEntity.status(apiResponse.getStatus()).body(apiResponse);

        } catch (Exception e) {
            System.err.println("Error accepting friend request: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ApiResponse.badRequest("Internal Server Error"));
        }
    }

    /**
     * API để từ chối yêu cầu kết bạn (hoặc hủy yêu cầu đã gửi)
     * @param authHeader Token của tôi
     * @param other_user_id ID của người kia
     */
    @DeleteMapping("/remove/{other_user_id}")
    @ResponseBody
    public ResponseEntity<?> removeFriendship(@RequestHeader("Authorization") String authHeader,
                                              @PathVariable("other_user_id") int other_user_id) {
        try {
            Users myUser = getCurrentUser(authHeader);
            if (myUser == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ApiResponse.unauthorized("Unauthorized access"));
            }

            // 1. Tìm kiếm mối quan hệ
            Friendship friendship = friendshipService.Check_Friend(other_user_id, myUser.getId());

            if (friendship == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponse.notFound("Friendship or pending request not found"));
            }

            // 2. Xóa/Hủy mối quan hệ (Không cần cập nhật trạng thái rejected, chỉ cần xóa)
            friendshipService.deleteFriendship(friendship); // Cần thêm method này vào Service

            ApiResponse<Void> apiResponse = ApiResponse.success(null, "Friendship removed/Request cancelled successfully");
            return ResponseEntity.status(apiResponse.getStatus()).body(apiResponse);

        } catch (Exception e) {
            System.err.println("Error removing friendship: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ApiResponse.badRequest("Internal Server Error"));
        }
    }


    /**
     * API để lấy danh sách bạn bè đã chấp nhận
     * @param authHeader Token của tôi
     */
    @GetMapping("/list")
    @ResponseBody
    public ResponseEntity<?> getAllFriends(@RequestHeader("Authorization") String authHeader) {
        try {
            Users myUser = getCurrentUser(authHeader);
            if (myUser == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ApiResponse.unauthorized("Unauthorized access"));
            }

            // Lấy danh sách Friendship có trạng thái Accepted
            List<Friendship> friendships = friendshipService.find_all_friendships(myUser.getId());

            // Chuyển đổi thành danh sách DTO để hiển thị thông tin người bạn
            List<FriendshipDTO> friendListDTO = friendships.stream()
                    .map(friendship -> new FriendshipDTO(friendship, myUser.getId())) // Cần constructor/method để lấy Users người bạn
                    .collect(Collectors.toList());

            ApiResponse<List<FriendshipDTO>> apiResponse = ApiResponse.success(friendListDTO, "Friends list retrieved successfully");
            return ResponseEntity.status(apiResponse.getStatus()).body(apiResponse);

        } catch (Exception e) {
            System.err.println("Error getting friends list: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ApiResponse.badRequest("Internal Server Error"));
        }
    }

    /**
     * API để lấy danh sách lời mời đã gửi hoặc đã nhận
     * @param authHeader Token của tôi
     * @param type 0: Đã gửi (Sent), 1: Đã nhận (Received)
     */
    @GetMapping("/invitations/{type}")
    @ResponseBody
    public ResponseEntity<?> getInvitations(@RequestHeader("Authorization") String authHeader,
                                            @PathVariable("type") int type) {
        try {
            Users myUser = getCurrentUser(authHeader);
            if (myUser == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ApiResponse.unauthorized("Unauthorized access"));
            }

            if (type != 0 && type != 1) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiResponse.badRequest("Type must be 0 (Sent) or 1 (Received)"));
            }

            List<Friendship> invitations = friendshipService.find_sent_invitations(myUser.getId(), type);
            String typeName = (type == 0) ? "Sent" : "Received";

            List<FriendshipDTO> invitationListDTO = invitations.stream()
                    .map(friendship -> new FriendshipDTO(friendship, myUser.getId()))
                    .collect(Collectors.toList());

            ApiResponse<List<FriendshipDTO>> apiResponse = ApiResponse.success(invitationListDTO, typeName + " invitations retrieved successfully");
            return ResponseEntity.status(apiResponse.getStatus()).body(apiResponse);

        } catch (Exception e) {
            System.err.println("Error getting invitations: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ApiResponse.badRequest("Internal Server Error"));
        }
    }


}
