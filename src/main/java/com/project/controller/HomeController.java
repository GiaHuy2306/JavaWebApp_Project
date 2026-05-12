package com.project.controller;

import com.project.repository.MentoringSessionRepository;
import com.project.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.security.Principal;
import java.util.Map;

@Controller
@RequiredArgsConstructor
public class HomeController {
    private final StatisticsService statsService;
    private final MentoringSessionRepository sessionRepo;

    @GetMapping("/admin/home")
    public String adminHome(Model model) {
        Map<String, Object> metrics = statsService.getAdminDashboardMetrics();
        model.addAllAttributes(metrics);

        Map<String, Long> topLecturers = statsService.getTop5LecturerStats();
        model.addAttribute("lNames", topLecturers.keySet());
        model.addAttribute("lCounts", topLecturers.values());
        return "admin/home";
    }

    @GetMapping("/lecturer/home")
    public String lecturerHome(Principal principal, Model model) {
        model.addAttribute("stats", statsService.getUserSessionStats(principal.getName(), true));
        return "lecturer/home";
    }

    @GetMapping("/student/home")
    public String studentHome(Principal principal, Model model) {
        String username = principal.getName();
        model.addAttribute("stats", statsService.getUserSessionStats(username, false));
        model.addAttribute("borrowedSessions", sessionRepo.findSessionsWithEquipmentByStudent(username));
        return "student/home";
    }
}
