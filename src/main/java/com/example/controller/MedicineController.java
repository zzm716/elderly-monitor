package com.example.controller; // 按照你图片的结构，这里应该是 com.example

import com.example.entity.Medicine; // 导入你刚建的实体
import com.example.repository.MedicineRepository; // 导入你刚建的仓库
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/medicine")
@CrossOrigin(origins = "*")
public class MedicineController {

    @Autowired
    private MedicineRepository medicineRepository;

    @PostMapping("/add")
    public Medicine addMedicine(@RequestBody Medicine medicine) {
        return medicineRepository.save(medicine);
    }

    @GetMapping("/all")
    public List<Medicine> getAll() {
        return medicineRepository.findAll();
    }
}