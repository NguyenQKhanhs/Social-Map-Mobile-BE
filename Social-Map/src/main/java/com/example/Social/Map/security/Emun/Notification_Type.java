package com.example.Social.Map.security.Emun;

public enum Notification_Type {
    FRIEND_REQUEST,        // Có người gửi lời mời kết bạn
    FRIEND_ACCEPTED,       // Lời mời kết bạn của bạn đã được chấp nhận

    POST_CREATED,          // Người bạn theo dõi vừa đăng bài (ảnh/video/text)
    POST_LIKED,            // Bài viết của bạn được ai đó like
    POST_COMMENTED,        // Bài viết của bạn được ai đó bình luận
    COMMENT_REPLIED,       // Bình luận của bạn được ai đó trả lời

    MESSAGE_RECEIVED,      // Bạn nhận được tin nhắn mới
    FOLLOWED_YOU,          // Có người mới follow bạn

    TAGGED_IN_POST,        // Bạn bị tag trong một bài viết
    TAGGED_IN_COMMENT,     // Bạn bị tag trong một bình luận

    POST_SHARED,           // Bài viết của bạn được ai đó chia sẻ
    STORY_UPLOADED,        // Người bạn theo dõi đăng story
    MENTIONED_IN_MESSAGE,  // Bạn bị mention trong tin nhắn nhóm

    EVENT_INVITE           // Ai đó mời bạn vào sự kiện
}
