package com.project.service;

import com.project.model.dto.ProfileDTO;
import com.project.model.entity.User;
import com.project.model.entity.UserProfile;
import com.project.model.entity.enums.Role;
import com.project.repository.UserProfileRepository;
import com.project.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

@Service
public class UserProfileService {

    private final UserProfileRepository userProfileRepository;
    private final UserRepository userRepository;

    public UserProfileService(UserProfileRepository userProfileRepository, UserRepository userRepository) {
        this.userProfileRepository = userProfileRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public UserProfile getProfile(String username) {
        return userProfileRepository.findByUserUsername(username)
                .orElseGet(() -> {
                    User user = userRepository.findByUsername(username)
                            .orElseThrow(() -> new RuntimeException("Lỗi nghiêm trọng: User không tồn tại"));

                    return createInitialProfile(user);
                });
    }

    @Transactional
    public void updateProfile(String username, ProfileDTO profileDTO) {
        UserProfile profile = userProfileRepository.findByUserUsername(username)
                .orElseThrow(() -> new RuntimeException("Profile không tồn tại"));
        profile.setFullName(profileDTO.getFullName());
        profile.setPhone(profileDTO.getPhone());
        profile.setDateOfBirth(profileDTO.getDateOfBirth());
        profile.setAddress(profileDTO.getAddress());
        userProfileRepository.save(profile);
    }

    @Transactional
    public UserProfile createInitialProfile(User user) {
        // Kiểm tra xem đã tồn tại chưa để tránh lỗi Duplicate
        return userProfileRepository.findByUser(user).orElseGet(() -> {
            UserProfile newProfile = UserProfile.builder()
                    .user(user)
                    .fullName(user.getUsername()) // Mặc định lấy username làm tên
                    .phone("0000000000")       // QUAN TRỌNG: Vượt qua @NotBlank phone
                    .address("Chưa cập nhật")
                    .build();
            return userProfileRepository.save(newProfile);
        });
    }

    @Transactional
    public void createProfile(User user, String fullName) {
        UserProfile profile = userProfileRepository.findByUserUsername(user.getUsername())
                .orElse(new UserProfile());

        profile.setUser(user);
        profile.setFullName(fullName);
        userProfileRepository.save(profile);
    }

    @Transactional
    public void changeUserRole(Long userId, Role newRole) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng"));

        // Thay đổi Role
        user.setRole(newRole);
        userRepository.save(user);

        // Nếu là giảng viên, có thể bổ sung thêm các logic nghiệp vụ khác tại đây
        // mà không cần dùng vòng lặp xử lý dữ liệu bên ngoài.
    }
}
