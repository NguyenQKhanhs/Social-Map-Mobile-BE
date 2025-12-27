package com.example.Social.Map.service.Google_Sevice;


import com.example.Social.Map.model.Client.Users;

import com.example.Social.Map.repository.Client.UsersRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;

@Service
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    @Autowired
    private UsersRepository userRepository;

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User oauth2User = super.loadUser(userRequest);
        String registrationId = userRequest.getClientRegistration().getRegistrationId();

        // Chỉ xử lý nếu là đăng nhập Google
        if ("google".equals(registrationId)) {
            return processGoogleUser(oauth2User);
        }

        return oauth2User;
    }

    private OAuth2User processGoogleUser(OAuth2User oauth2User) {
        Map<String, Object> attributes = oauth2User.getAttributes();
        String googleId = (String) attributes.get("sub");
        String email = (String) attributes.get("email");
        String name = (String) attributes.get("name");
        String picture = (String) attributes.get("picture");

        // 1. Tìm người dùng bằng Google ID (provider_id)
        Users user = userRepository.findByProviderId(googleId)
                .orElse(null);

        if (user == null) {
            // 2. Nếu không tìm thấy, tạo người dùng mới
            user = new Users();
            user.setProviderId(googleId);
            user.setProvider("google");
            user.setUsername(email.substring(0, email.indexOf('@'))); // Lấy phần đầu email làm username tạm
            user.setEmail(email);
            user.setFull_name(name);
            user.setAvatar_url(picture);
            user.setCreated_at(LocalDateTime.now());
        } else {
            // 3. Nếu đã có, chỉ cập nhật thông tin cần thiết
            user.setFull_name(name);
//            user.setAvatar_url(picture);
            user.setUpdated_at(LocalDateTime.now());
        }

        userRepository.save(user);

        // Trả về đối tượng OAuth2User đã được tùy chỉnh (nếu cần, nhưng ở đây ta dùng JWT)
        // Hiện tại, ta chỉ cần đảm bảo người dùng được lưu vào DB.
        // Việc tạo và trả về JWT sẽ được xử lý sau khi xác thực thành công.
        return oauth2User;
    }






}