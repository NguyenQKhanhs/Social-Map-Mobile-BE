package com.example.Social.Map.repository.Client;


import com.example.Social.Map.model.Client.Users;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UsersRepository extends JpaRepository<Users,Integer> {
    // Phương thức tìm người dùng bằng provider ID (ID của Google)
    Optional<Users> findByProviderId(String providerId);

    // Phương thức tìm người dùng bằng email
    Optional<Users> findByEmail(String email);

    @Query("SELECT u.id FROM Users u WHERE u.email = :email")
    Optional<Integer> findIdByEmail(String email);


}
