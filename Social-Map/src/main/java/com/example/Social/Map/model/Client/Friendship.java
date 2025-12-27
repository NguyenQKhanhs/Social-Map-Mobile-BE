package com.example.Social.Map.model.Client;


import com.example.Social.Map.security.Emun.Friend_Status;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
@Entity
@Getter
@Setter
@Table(name="friendship")
public class Friendship {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    // Trường user_id trong DB được ánh xạ tới đối tượng User
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private Users user; // Người gửi yêu cầu kết bạn

    // Trường friend_id trong DB được ánh xạ tới đối tượng User
    @ManyToOne
    @JoinColumn(name = "friend_id", nullable = false)
    private Users friend; // Người nhận yêu cầu kết bạn

    private Friend_Status status = Friend_Status.Waiting; // pending, accepted, rejected


}
