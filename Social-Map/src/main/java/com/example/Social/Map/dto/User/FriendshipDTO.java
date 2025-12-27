package com.example.Social.Map.dto.User;

import com.example.Social.Map.model.Client.Friendship;
import com.example.Social.Map.model.Client.Users;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class FriendshipDTO {
    private int id; // ID của Friendship
    private String status;
    private Users friendInfo; // Thông tin người bạn

    // Constructor cho gửi yêu cầu (trả về thông tin người nhận)
    public FriendshipDTO(Friendship friendship) {
        this.id = friendship.getId();
        this.status = friendship.getStatus().name();
        this.friendInfo = friendship.getFriend(); // Lấy người nhận
    }

    // Constructor cho danh sách bạn bè và lời mời (lấy thông tin của người không phải là tôi)
    public FriendshipDTO(Friendship friendship, int myId) {
        this.id = friendship.getId();
        this.status = friendship.getStatus().name();

        // Xác định ai là người bạn (không phải tôi)
        if (friendship.getUser().getId() == myId) {
            this.friendInfo = friendship.getFriend(); // Tôi là User -> Friend là người bạn
        } else {
            this.friendInfo = friendship.getUser(); // Tôi là Friend -> User là người bạn
        }
    }
}