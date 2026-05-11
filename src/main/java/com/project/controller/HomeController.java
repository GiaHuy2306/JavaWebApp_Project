package com.project.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    // Trang chủ của Admin
    @GetMapping("/admin/home")
    public String adminHome() {
        return "admin/home"; // Trỏ đến file templates/admin/home.html
    }

    // Trang chủ của Giảng viên
    @GetMapping("/lecturer/home")
    public String lecturerHome() {
        return "lecturer/home"; // Trỏ đến file templates/lecturer/home.html
    }

    // Trang chủ của Sinh viên
    @GetMapping("/student/home")
    public String studentHome() {
        return "student/home"; // Trỏ đến file templates/student/home.html
    }
}
