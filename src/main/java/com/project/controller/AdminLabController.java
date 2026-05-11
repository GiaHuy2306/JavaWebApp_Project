package com.project.controller;

import com.project.model.entity.enums.StatusMentor;
import com.project.repository.MentoringSessionRepository;
import com.project.service.MentoringService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin/lab")
public class AdminLabController {

    private final MentoringSessionRepository sessionRepo;
    private final MentoringService mentoringService;

    public AdminLabController(MentoringSessionRepository sessionRepo, MentoringService mentoringService) {
        this.sessionRepo = sessionRepo;
        this.mentoringService = mentoringService;
    }

    @GetMapping("/pending-approval")
    public String showPendingLab(Model model) {
        // Lấy các ca đã được giảng viên chọn phòng (CONFIRM) nhưng cần Admin xác nhận bàn giao
        model.addAttribute("sessions", sessionRepo.findAllByStatus(StatusMentor.CONFIRM));
        return "admin/lab-approval-list";
    }

    @PostMapping("/approve/{id}")
    public String approveLab(@PathVariable("id") Long id) {
        // Gọi service để chuyển active của phòng Lab từ true -> false
        mentoringService.adminApproveLabRoom(id);
        return "redirect:/admin/lab/pending-approval?success";
    }
}
