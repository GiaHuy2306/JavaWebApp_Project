package com.project.controller;

import com.project.model.dto.ProfileDTO;
import com.project.model.entity.User;
import com.project.repository.UserRepository;
import com.project.service.UserProfileService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.security.Principal;

@Controller
@RequestMapping("/user-profile")
public class UserProfileController {

    private final UserProfileService userProfileService;
    private final UserRepository userRepository; // Bổ sung thêm UserRepository

    public UserProfileController(UserProfileService userProfileService, UserRepository userRepository) {
        this.userProfileService = userProfileService;
        this.userRepository = userRepository;
    }

    @GetMapping
    public String showProfile(Model model, Principal principal) {

        if (principal == null) {
            return "redirect:/login";
        }

        // Lấy thông tin User (để hiển thị Email, Role chỉ đọc)
        User user = userRepository.findByUsername(principal.getName())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy user"));

        var profile = userProfileService.getProfile(principal.getName());

        ProfileDTO dto = new ProfileDTO();
        dto.setFullName(profile.getFullName());
        dto.setPhone(profile.getPhone());
        dto.setDateOfBirth(profile.getDateOfBirth());
        dto.setAddress(profile.getAddress());

        // Đẩy ra Model CẢ User VÀ ProfileDTO
        model.addAttribute("user", user);
        model.addAttribute("profileDTO", dto);

        return "user-profile";
    }

    @PostMapping
    public String updateProfile(
            @Valid @ModelAttribute("profileDTO") ProfileDTO profileDTO,
            BindingResult result,
            Principal principal,
            Model model) {

        if (result.hasErrors()){
            // Nếu có lỗi, cũng cần đẩy lại User ra Model để form không bị mất các trường hiển thị tĩnh
            User user = userRepository.findByUsername(principal.getName()).orElse(null);
            model.addAttribute("user", user);
            return "user-profile";
        }

        userProfileService.updateProfile(principal.getName(), profileDTO);

        // Thêm ?success để hiển thị thông báo
        return "redirect:/user-profile?success";
    }
}