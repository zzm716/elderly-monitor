package com.example.repository;

import com.example.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

// 将 Integer 改为 Long，与 User 类中的 id 类型保持一致
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    Optional<User> findByUsernameAndPassword(String username, String password);

    // 商业级新增：通过身份证查找用户
    Optional<User> findByIdCard(String idCard);
}