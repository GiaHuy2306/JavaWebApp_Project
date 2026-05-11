package com.project.service;

import com.project.model.dto.RegisterDTO;
import com.project.model.entity.User;
import com.project.model.entity.UserProfile;
import com.project.model.entity.enums.Role;
import com.project.repository.UserProfileRepository;
import com.project.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserProfileService userProfileService;

    public AuthService(UserRepository userRepository, UserProfileService userProfileService, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.userProfileService = userProfileService;
        this.passwordEncoder = passwordEncoder;
    }

    public void register(RegisterDTO registerDTO) {
        if (!registerDTO.getPassword().equals(registerDTO.getConfirmPassword())) {
            throw new RuntimeException("Mật khẩu xác nhận không khớp");
        }

        if (userRepository.existsByUsername(registerDTO.getUsername())){
            throw new RuntimeException("Tên đăng nhập đã tồn tại");
        }

        if (userRepository.existsByEmail(registerDTO.getEmail())){
            throw new RuntimeException("Email đã tồn tại");
        }

        User user = User.builder()
                .username(registerDTO.getUsername())
                .password(passwordEncoder.encode(registerDTO.getPassword()))
                .email(registerDTO.getEmail())
                .role(Role.STUDENT)
                .status(true)
                .build();

        userRepository.save(user);

        userProfileService.createProfile(user, registerDTO.getFullName());
    }
}
