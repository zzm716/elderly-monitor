package com.example.service;

import com.example.entity.Medicine;
import com.example.repository.MedicineRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service // 🔥 必须有这个注解，解决 "No beans of type found"
public class MedicineService {

    @Autowired
    private MedicineRepository medicineRepository;

    // 🔥 必须有这个方法，解决 "Cannot resolve method 'findAll'"
    public List<Medicine> findAll() {
        return medicineRepository.findAll();
    }

    public void save(Medicine medicine) {
        medicineRepository.save(medicine);
    }
}