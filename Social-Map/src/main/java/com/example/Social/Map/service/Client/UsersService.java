package com.example.Social.Map.service.Client;

import com.example.Social.Map.model.Client.Users;
import com.example.Social.Map.repository.Client.UsersRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

@Service
public class UsersService {

    @Autowired
    private UsersRepository usersRepository;

    // ==============================
    // BASIC METHODS (GIỮ NGUYÊN)
    // ==============================

    public Users getUserByEmail(String email) {
        return usersRepository.findByEmail(email).orElse(null);
    }

    public Integer getUsersIdByEmail(String email) {
        return usersRepository.findIdByEmail(email).orElse(null);
    }

    public Boolean updateUsers(Users users) {
        usersRepository.save(users);
        return true;
    }

    public Users getUserById(int id) {
        return usersRepository.findById(id).orElse(null);
    }

    // ==============================
    // 🔥 GOOGLE OAUTH – QUAN TRỌNG
    // ==============================

    /**
     * Tìm user theo email
     * Nếu chưa tồn tại → TỰ TẠO
     */
    public Users findOrCreateByGoogle(OAuth2User oauth2User) {

        String email = oauth2User.getAttribute("email");

        if (email == null) {
            throw new RuntimeException("Google account has no email");
        }

        Users user = usersRepository.findByEmail(email).orElse(null);

        // 🆕 User chưa tồn tại → CREATE
        if (user == null) {
            user = new Users();
            user.setEmail(email);
            user.setUsername(oauth2User.getAttribute("name"));
            user.setRole("ROLE_USER");

            usersRepository.save(user);

            System.out.println("🆕 Created new Google user: " + email);
        }

        return user;
    }
}
