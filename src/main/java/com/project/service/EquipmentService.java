package com.project.service;

import com.project.model.entity.Equipment;
import com.project.repository.EquipmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class EquipmentService {
    @Autowired
    private EquipmentRepository equipmentRepo;

    public List<Equipment> findAll() { return equipmentRepo.findAll(); }

    public void save(Equipment equipment) {
        if (equipment.getId() == null) {
            equipment.setCreatedAt(LocalDateTime.now());

            if (equipment.getVersion() == null){
                equipment.setVersion(0);
            }
        }else {
            Equipment existing = equipmentRepo.findById(equipment.getId()).orElse(null);
            if (existing != null){
                equipment.setCreatedAt(existing.getCreatedAt());
            }
        }
        equipment.setUpdatedAt(LocalDateTime.now());
        equipmentRepo.save(equipment);
    }

    public void delete(Long id) { equipmentRepo.deleteById(id); }

    public Equipment findById(Long id) {
        return equipmentRepo.findById(id).orElseThrow(() -> new RuntimeException("Không thấy thiết bị"));
    }
}
