package com.project.controller;

import com.project.model.entity.Equipment;
import com.project.service.EquipmentService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/equipment")
public class AdminEquipmentController {

    @Autowired
    private EquipmentService equipmentService;

    // Trang danh sách
    @GetMapping
    public String list(Model model) {
        model.addAttribute("equipments", equipmentService.findAll());
        return "admin/equipment-list";
    }

    // 1. Dùng chung cho THÊM MỚI
    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("equipment", new Equipment()); // Object rỗng
        model.addAttribute("pageTitle", "Thêm thiết bị mới");
        return "admin/equipment-form";
    }

    // 2. Dùng chung cho CHỈNH SỬA
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable("id") Long id, Model model) {
        model.addAttribute("equipment", equipmentService.findById(id)); // Object có dữ liệu
        model.addAttribute("pageTitle", "Chỉnh sửa thiết bị");
        return "admin/equipment-form";
    }

    // 3. Xử lý LƯU (Dùng chung cho cả 2)
    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("equipment") Equipment equipment, BindingResult result) {
        if (result.hasErrors()) {
            return "admin/equipment-form";
        }
        equipmentService.save(equipment);
        return "redirect:/admin/equipment?success";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable("id") Long id) {
        equipmentService.delete(id);
        return "redirect:/admin/equipment?success";
    }
}