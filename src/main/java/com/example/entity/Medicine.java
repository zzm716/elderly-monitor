package com.example.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "medicine_info")
public class Medicine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String medicineName;

    // 重点：这里改成了 String，下面的 get/set 也必须是 String
    private String maxMonthlyLimit;

    private Boolean isPrescription = false;

    // 空构造函数（Hibernate 必须要有）
    public Medicine() {}

    // Getter 和 Setter
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getMedicineName() { return medicineName; }
    public void setMedicineName(String medicineName) { this.medicineName = medicineName; }

    public String getMaxMonthlyLimit() { return maxMonthlyLimit; }
    public void setMaxMonthlyLimit(String maxMonthlyLimit) { this.maxMonthlyLimit = maxMonthlyLimit; }

    public Boolean getIsPrescription() { return isPrescription; }
    public void setIsPrescription(Boolean isPrescription) { this.isPrescription = isPrescription; }
}