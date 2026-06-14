package com.example.entity; // 建议移动到 entity 包下，如果没动文件夹就保持 package com.example;

import jakarta.persistence.*;

@Entity
@Table(name = "health_info")
public class HealthRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;            // 患者姓名

    @Column(name = "id_card")
    private String idCard;          // 身份证号
    private String diseaseName;     // 慢性病名称 (前端合并后的字符串)



    @Column(columnDefinition = "TEXT")
    private String diagnosticDesc;  // 详细诊断描述 (包含病症、药品、药量的详细拼接)

    private String status;          // 状态 (如：正常 / 审核中)
    private String auditStatus;     // 【新增】审核状态 (如：待审核 / 已通过)

    @Column(length = 512)
    private String blockchainHash;  // 区块链哈希值

    private String doctorName;      // 审核医生

    // 原有的心率血压可以保留（演示用），也可以不传
    private Integer heartRate;
    private String bloodPressure;

    // --- 标准 Getter 和 Setter ---

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getIdCard() { return idCard; }
    public void setIdCard(String idCard) { this.idCard = idCard; }

    public String getDiseaseName() { return diseaseName; }
    public void setDiseaseName(String diseaseName) { this.diseaseName = diseaseName; }

    public String getDiagnosticDesc() { return diagnosticDesc; }
    public void setDiagnosticDesc(String diagnosticDesc) { this.diagnosticDesc = diagnosticDesc; }


    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getAuditStatus() { return auditStatus; }
    public void setAuditStatus(String auditStatus) { this.auditStatus = auditStatus; }

    public String getBlockchainHash() { return blockchainHash; }
    public void setBlockchainHash(String blockchainHash) { this.blockchainHash = blockchainHash; }

    public String getDoctorName() { return doctorName; }
    public void setDoctorName(String doctorName) { this.doctorName = doctorName; }

    public Integer getHeartRate() { return heartRate; }
    public void setHeartRate(Integer heartRate) { this.heartRate = heartRate; }

    public String getBloodPressure() { return bloodPressure; }
    public void setBloodPressure(String bloodPressure) { this.bloodPressure = bloodPressure; }
}