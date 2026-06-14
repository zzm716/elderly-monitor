package com.example.controller;

import com.example.entity.HealthRecord;
import com.example.entity.Medicine;
import com.example.entity.PurchaseRecord;
import com.example.entity.User;
import com.example.repository.HealthRepository;
import com.example.repository.MedicineRepository;
import com.example.repository.UserRepository;
import com.example.repository.PurchaseRecordRepository;
import com.example.service.BlockchainService;
import com.example.service.MedicineService;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class HealthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MedicineService medicineService;

    @Autowired
    private BlockchainService blockchainService;

    @Autowired
    private HealthRepository healthRepository;

    @Autowired
    private MedicineRepository medicineRepository;

    @Autowired
    private PurchaseRecordRepository purchaseRecordRepository;

    // --- 登录注册 ---
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody User loginUser) {
        return userRepository.findByUsernameAndPassword(loginUser.getUsername(), loginUser.getPassword())
                .map(user -> ResponseEntity.ok(user))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED).build());
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody User newUser) {
        if (userRepository.findByUsername(newUser.getUsername()).isPresent()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("该用户名已存在，请换一个！");
        }

        if (newUser.getRole() == null) newUser.setRole(2);
        userRepository.save(newUser);
        return ResponseEntity.ok("注册成功");
    }

    // --- 健康记录查询与录入 ---
    @GetMapping("/health/all")
    public List<HealthRecord> getAll() {
        return healthRepository.findAll();
    }

    @PostMapping("/health/certify")
    public ResponseEntity<?> certifyDisease(@RequestBody HealthRecord record) {

        // 1. 如果前端传了状态（比如“待医生审核”），就用传过来的；没传才默认“正常”
        if (record.getStatus() == null || record.getStatus().isEmpty()) {
            record.setStatus("正常");
        }

        // 2. 审核状态同理：如果是医生提交的诊断，设为已通过；如果是患者申请，设为待审核
        if (record.getAuditStatus() == null || record.getAuditStatus().isEmpty()) {
            // 如果 status 是待医生审核，那么 auditStatus 应该是待处理
            if ("待医生审核".equals(record.getStatus())) {
                record.setAuditStatus("待处理");
            } else {
                record.setAuditStatus("已通过");
            }
        }

        String blockchainData = "患者:" + record.getName() + "|病症:" + record.getDiseaseName();
        String txHash = blockchainService.sendDataToChain(blockchainData);
        record.setBlockchainHash(txHash);

        healthRepository.save(record);
        return ResponseEntity.ok("数据已同步至区块链并存入数据库");
    }

    // --- 药品管理 ---
    @PostMapping("/health/add-medicine")
    public String addMedicine(@RequestBody Medicine medicine) {
        medicineService.save(medicine);
        return "SUCCESS";
    }

    @GetMapping("/health/all-medicines")
    public List<Medicine> getAllMedicines() {
        return medicineService.findAll();
    }

    // --- 核心比对逻辑（不再偷懒的版本） ---
    @GetMapping("/health/get-remaining")
    public ResponseEntity<?> getRemaining(@RequestParam String idCard, @RequestParam String medicineName) {
        Medicine med = medicineRepository.findByMedicineName(medicineName);

        // 调试打印：如果控制台打印出 med is null，说明药名匹配失败（可能有空格）
        System.out.println("查询药品：" + medicineName + " 结果：" + (med == null ? "未找到" : med.getMaxMonthlyLimit()));

        if (med == null || med.getMaxMonthlyLimit() == null) {
            return ResponseEntity.ok(Map.of("limit", 0, "bought", 0, "remaining", 0));
        }

        int limit = 0;
        try {
            String rawLimit = String.valueOf(med.getMaxMonthlyLimit());
            // 1. 只保留数字
            String cleanNumber = rawLimit.replaceAll("[^0-9]", "");

            if (!cleanNumber.isEmpty()) {
                limit = Integer.parseInt(cleanNumber);
                System.out.println("成功解析限额数字为: " + limit); // 增加这一行，方便你在控制台确认
            } else {
                System.out.println("警告：限额字符串中没有找到数字！原字符串是: " + rawLimit);
            }
        } catch (Exception e) {
            System.out.println("解析限额失败，原因: " + e.getMessage());
            limit = 0;
        }

        // 2. 查本月已购 (来自 PurchaseRecord 表)
        Integer bought = purchaseRecordRepository.sumBoughtThisMonth(idCard, medicineName);
        if (bought == null) bought = 0;

        // 3. 返回前端需要的 qData
        Map<String, Object> result = new HashMap<>();
        result.put("limit", limit);
        result.put("bought", bought);
        result.put("remaining", Math.max(0, limit - bought));
        result.put("unit", "盒");
        return ResponseEntity.ok(result);
    }

    @PostMapping("/health/buy-medicine")
    public ResponseEntity<?> buyMedicine(@RequestBody Map<String, String> request) {
        String idCard = request.get("idCard");
        String medicineName = request.get("medicineName");
        int count = Integer.parseInt(request.get("count")); // 购买的数量

        // 创建一条购买记录
        PurchaseRecord record = new PurchaseRecord();
        record.setIdCard(idCard);
        record.setMedicineName(medicineName);
        record.setBuyCount(count); // 对应数据库里的 buy_amount 字段
        record.setBuyDate(java.time.LocalDateTime.now()); // 记录购买时间

        purchaseRecordRepository.save(record);

        return ResponseEntity.ok(Map.of("message", "购药成功！"));
    }

    @PostMapping("/health/confirm-purchase")
    public ResponseEntity<?> confirmPurchase(@RequestBody Map<String, Object> payload) {
        String idCard = (String) payload.get("idCard");
        String medicineName = (String) payload.get("medicineName");
        int amount = Integer.parseInt(payload.get("amount").toString());

        PurchaseRecord record = new PurchaseRecord();
        record.setIdCard(idCard);
        record.setMedicineName(medicineName);
        record.setBuyCount(amount); // 使用你 Entity 里的 buyCount
        record.setBuyDate(java.time.LocalDateTime.now()); // 记录当前时间

        purchaseRecordRepository.save(record);
        return ResponseEntity.ok(Map.of("success", true, "message", "购药记录已同步至数据库"));
    }

    // 1. 增加一个审核处理接口
    @PostMapping("/health/audit-process")
    public ResponseEntity<?> auditProcess(@RequestBody Map<String, String> payload) {
        String id = payload.get("id");
        String action = payload.get("action"); // "approve" 或 "reject"

        // 找到那条原始申请记录
        HealthRecord record = healthRepository.findById(Long.parseLong(id)).orElse(null);
        if (record == null) return ResponseEntity.badRequest().body("找不到记录");

        if ("approve".equals(action)) {
            record.setStatus("已通过");
            record.setDiagnosticDesc(record.getDiagnosticDesc() + " (医师已核准)");
        } else {
            record.setStatus("已驳回");
        }

        healthRepository.save(record);
        return ResponseEntity.ok("操作成功");
    }

    // --- 实名绑定 ---
    @Transactional
    @PostMapping("/user/bindIdCard")
    public ResponseEntity<?> bindIdCard(@RequestBody User info) {
        return userRepository.findByUsername(info.getUsername())
                .map(user -> {
                    if (user.getIdCard() != null && !user.getIdCard().isEmpty()) {
                        return ResponseEntity.status(HttpStatus.FORBIDDEN).body("已实名");
                    }
                    user.setIdCard(info.getIdCard());
                    userRepository.save(user);
                    return ResponseEntity.ok("绑定成功");
                })
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }
}