package com.project.service;

import com.project.model.entity.Department;
import com.project.repository.DepartmentRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class DepartmentService {

    private final DepartmentRepository departmentRepo;

    public DepartmentService(DepartmentRepository departmentRepo) {
        this.departmentRepo = departmentRepo;
    }

    public List<Department> findAll() {
        return departmentRepo.findAll();
    }

    public void save(Department department) {
        departmentRepo.save(department);
    }

    public void delete(Long id) {
        departmentRepo.deleteById(id);
    }

    public Department findById(Long id) {
        return departmentRepo.findById(id).orElseThrow(() -> new RuntimeException("Không tìm thấy khoa"));
    }
}