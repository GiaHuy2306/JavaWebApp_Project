package com.project.controller;

import com.project.model.entity.Department;
import com.project.repository.DepartmentRepository;
import com.project.service.DepartmentService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/departments")
public class AdminDepartmentController {

    private final DepartmentService departmentService;

    public AdminDepartmentController(DepartmentService departmentService) {
        this.departmentService = departmentService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("departments", departmentService.findAll());
        model.addAttribute("newDepartment", new Department());
        return "admin/department-list";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("newDepartment") Department department, BindingResult result) {
        if (result.hasErrors()) {
            return "admin/department-list";
        }
        departmentService.save(department);
        return "redirect:/admin/departments?success";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        departmentService.delete(id);
        return "redirect:/admin/departments?deleted";
    }
}
