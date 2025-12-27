package com.example.Social.Map.service.Client;

import com.example.Social.Map.model.Client.Friendship;
import com.example.Social.Map.model.Client.Users;
import com.example.Social.Map.repository.Client.FriendshipRepository;
import com.example.Social.Map.security.Emun.Friend_Status;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class FriendshipService {
    @Autowired
    private FriendshipRepository friendshipRepository;
    public Friendship Check_Friend(int friend_check_id, int my_id)
    {
        return friendshipRepository.findFriendshipBetweenUsers(friend_check_id, my_id).orElse(null);
    }
    public boolean Update_orCrate_Friend(Friendship friendship){
        friendshipRepository.save(friendship);
        return true;
    }
    /// tìm tất cả bạn bè
    public List<Friendship> find_all_friendships(int my_id){
      return friendshipRepository.findByUserOrFriendAndStatus(my_id,Friend_Status.Accepted);
    };
    /// tìm lời mời đã gửi hoặc đã nhân
    /// my_id id của tôi
    /// ordinal 0 : là tìm lời mời đã gửi , 1: là tìm lời mời xác nhận
    public  List<Friendship> find_sent_invitations(int my_id,int ordinal){
        List<Friendship> my_Friendship = friendshipRepository.findByUserOrFriendAndStatus(my_id,Friend_Status.Waiting);
        List<Friendship> data = new ArrayList<>();
        for(Friendship friendship:my_Friendship){
            if(friendship.getUser().getId()==my_id){
                if(ordinal==0) {
                    data.add(friendship);
                }

            }else {
                if(ordinal==1) {
                    data.add(friendship);
                }
            }
        }
        return data;

    }

    public Friendship update_Friendship(Friendship new_Friendship){
        return friendshipRepository.save(new_Friendship);
    }

    // Method mới để xóa mối quan hệ (cho hủy/từ chối/hủy kết bạn)
    public void deleteFriendship(Friendship friendship) {
        friendshipRepository.delete(friendship);
    }
    public Friendship sendFriendRequest(Users sender, Users receiver) {
        Friendship friendship = Check_Friend(receiver.getId(), sender.getId());
        if (friendship == null) {
            friendship = new Friendship();
            friendship.setUser(sender); // Người gửi
            friendship.setFriend(receiver); // Người nhận
        }
        friendship.setStatus(Friend_Status.Waiting); // Đặt trạng thái là chờ
        return friendshipRepository.save(friendship);
    }
}
