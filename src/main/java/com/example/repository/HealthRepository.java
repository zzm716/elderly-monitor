package com.example.repository; // 既然它在 repository 文件夹下，包名要改

import com.example.entity.HealthRecord; // 必须要这一行，告诉它去哪里找 HealthRecord
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface HealthRepository extends JpaRepository<HealthRecord, Long> {
}