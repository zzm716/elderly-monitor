package com.example.repository;

import com.example.entity.PurchaseRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface PurchaseRecordRepository extends JpaRepository<PurchaseRecord, Long> {
    // 使用 JPQL 统计该用户本月购买某药品的总数
    @Query("SELECT SUM(p.buyCount) FROM PurchaseRecord p WHERE p.idCard = ?1 AND p.medicineName = ?2")
    Integer sumBoughtThisMonth(String idCard, String medicineName);
}