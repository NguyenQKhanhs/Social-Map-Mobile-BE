package com.example.Social.Map.model.Client;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import jakarta.persistence.Id;

import java.time.LocalDate;
import java.time.LocalDateTime;


@Getter
@Setter
@Entity
@Table(name = "users")
public class Users {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    ///id người dùng
    private int id;

    @Column(length = 50, unique = true, nullable = false)
    /// tên nhanh của người dùng
    private String username;

    @Column(length = 100, unique = true, nullable = false)
    /// email của người dùng
    private String email;

    @Column(length = 255)
    /// mất khẩu của người dùng , có thể có hoặc không
    private String password;

    @Column(length = 100)
    /// họ và tên người dùng
    private String full_name;



    @Column(columnDefinition = "TEXT")
    /// hình ảnh avata người dùng
    private String avatar_url;

    //// ngày sinh nhật
    private LocalDate date_of_birth;

    @Column(length = 255)
    /// id nếu đăng nhập gg hoặc facebook do gogole tự cung cấp
    private String providerId; // id do Google cung cấp (sub)

    @Column(length = 10)
    /// giới tính
    private String gender;

    @Column(length = 50)
    /// lưu xem người dùng đăng nhập bằng gogole hay tự tạo tào khoản
    private String provider; // "google" hoặc "local"

    @Column(columnDefinition = "TEXT")
    private String bio;
    private LocalDateTime created_at;
    private LocalDateTime updated_at;
    /// Số tiền người dùng có
    private int coins;

    // ✅ thêm role
    @Column(length = 20)
    private String role = "ROLE_USER"; // mặc định người dùng thường

}