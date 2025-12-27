package com.example.Social.Map.repository.Client;

import com.example.Social.Map.model.Client.Friendship;
import com.example.Social.Map.security.Emun.Friend_Status;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

@Repository
public interface FriendshipRepository extends JpaRepository<Friendship, Integer> {

    @Query("SELECT f FROM Friendship f WHERE (f.user.id = :userId AND f.friend.id = :friendId) OR (f.user.id = :friendId AND f.friend.id = :userId)")
    Optional<Friendship> findFriendshipBetweenUsers(@Param("userId") int userId, @Param("friendId") int friendId);


    // PHƯƠNG THỨC MỚI: Tìm kiếm tất cả Friendship của một User (dù là người gửi hay người nhận) theo trạng thái
    @Query("SELECT f FROM Friendship f WHERE (f.user.id = :userId OR f.friend.id = :userId) AND f.status = :status")
    List<Friendship> findByUserOrFriendAndStatus(@Param("userId") int userId, @Param("status") Friend_Status status);

}
