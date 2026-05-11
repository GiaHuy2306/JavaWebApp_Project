package com.project.controller;

import com.project.model.entity.Lecturer;
import com.project.model.entity.User;
import com.project.model.entity.enums.Role;
import com.project.repository.DepartmentRepository;
import com.project.repository.LecturerRepository;
import com.project.repository.UserRepository;
import com.project.service.UserProfileService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@Controller
@RequestMapping("/admin/users")
public class AdminUserController {

    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final LecturerRepository lecturerRepository;
    private final UserProfileService userProfileService; // Thêm service này

    public AdminUserController(UserRepository userRepository,
                               DepartmentRepository departmentRepository,
                               LecturerRepository lecturerRepository,
                               UserProfileService userProfileService) {
        this.userRepository = userRepository;
        this.departmentRepository = departmentRepository;
        this.lecturerRepository = lecturerRepository;
        this.userProfileService = userProfileService;
    }

    @GetMapping
    public String listUsers(Model model) {
        // Sử dụng phương thức truy vấn có JOIN Profile đã nói ở bước trước để tối ưu
        model.addAttribute("users", userRepository.findAll());
        return "admin/user-list";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable("id") Long id, Model model) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Người dùng không tồn tại"));

        model.addAttribute("user", user);
        // Lấy tên hiện tại từ Profile để hiển thị lên form sửa
        String currentFullName = userProfileService.getProfile(user.getUsername()).getFullName();
        model.addAttribute("fullName", currentFullName);

        model.addAttribute("departments", departmentRepository.findAll());
        return "admin/user-form";
    }

    @PostMapping("/update")
    public String updateUser(@Valid @ModelAttribute("user") User user,
                             @RequestParam("fullName") String fullName, // Nhận thêm fullName từ form
                             BindingResult result, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("departments", departmentRepository.findAll());
            return "admin/user-form";
        }

        User existingUser = userRepository.findById(user.getId()).orElseThrow();
        existingUser.setEmail(user.getEmail());
        existingUser.setRole(user.getRole());

        // Cập nhật Họ tên vào UserProfile (Giải quyết triệt để lỗi null ở hình b27c15)
        userProfileService.createProfile(existingUser, fullName);

        if (user.getRole() == Role.LECTURER) {
            existingUser.setDepartment(user.getDepartment());
            userRepository.save(existingUser);

            Lecturer lecturer = lecturerRepository.findByUserId(existingUser.getId()).orElse(new Lecturer());
            lecturer.setUser(existingUser);
            lecturer.setDepartment(user.getDepartment());
            lecturerRepository.save(lecturer);
        } else {
            existingUser.setDepartment(null);
            userRepository.save(existingUser);
            // Sử dụng logic xóa an toàn nếu cần
            lecturerRepository.findByUserId(existingUser.getId()).ifPresent(lecturerRepository::delete);
        }
        return "redirect:/admin/users?success";
    }
}