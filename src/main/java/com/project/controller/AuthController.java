package com.project.controller;

import com.project.model.dto.LoginDTO;
import com.project.model.dto.RegisterDTO;
import com.project.repository.UserRepository;
import com.project.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class AuthController {

    private final AuthService authService;
    private final UserRepository userRepository;

    public AuthController(AuthService authService, UserRepository userRepository) {
        this.authService = authService;
        this.userRepository = userRepository;
    }

    @GetMapping("/login")
    public String showLogin(Model model) {
        model.addAttribute("loginDTO", new LoginDTO());
        return "login";
    }

    @GetMapping("/register")
    public String showRegister(Model model) {
        model.addAttribute("registerDTO", new RegisterDTO());
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("registerDTO") RegisterDTO registerDTO,
                           BindingResult result) {

        if (result.hasErrors()){
            return "register";
        }

        if (!registerDTO.getPassword().equals(registerDTO.getConfirmPassword())){
            result.rejectValue("confirmPassword", "error.confirmPassword", "Xác nhận mật khẩu không khớp");
        }

        if (userRepository.existsByUsername(registerDTO.getUsername())){
            result.rejectValue("username", "error.username", "Username đã tồn tại");
        }

        if (userRepository.existsByEmail(registerDTO.getEmail())){
            result.rejectValue("email", "error.email", "Email đã tồn tại");
        }

        if (result.hasErrors()){
            return "register";
        }

        authService.register(registerDTO);
        return "redirect:/login?success";
    }

}
