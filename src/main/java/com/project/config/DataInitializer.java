package com.project.config;

import com.project.model.entity.Department;
import com.project.model.entity.Equipment;
import com.project.model.entity.LabRoom;
import com.project.model.entity.User;
import com.project.model.entity.enums.Role;
import com.project.repository.DepartmentRepository;
import com.project.repository.EquipmentRepository;
import com.project.repository.LabRoomRepository;
import com.project.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Configuration
public class DataInitializer {
    private final UserRepository userRepo;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepo, PasswordEncoder passwordEncoder) {
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
    }

    @Bean
    CommandLineRunner initAdmin() {
        return args -> {
            if (!userRepo.existsByUsername("admin")) {
                User admin = User.builder()
                        .username("admin")
                        .email("admin@gmail.com")
                        .password(passwordEncoder.encode("123456"))
                        .role(Role.ADMIN)
                        .status(true)
                        .build();
                userRepo.save(admin);
                System.out.println(">>> Admin created!");
            }

            if (!userRepo.existsByUsername("lecturer1")) {
                User lecturer = User.builder()
                        .username("lecturer1")
                        .email("lecturer1@gmail.com")
                        .password(passwordEncoder.encode("123456"))
                        .role(Role.LECTURER)
                        .status(true)
                        .build();
                userRepo.save(lecturer);
                System.out.println(">>> Lecturer created!");
            }
        };
    }

    @Bean
    CommandLineRunner initData(DepartmentRepository deptRepo,
                               EquipmentRepository equipRepo,
                               LabRoomRepository labRepo) { // Inject thêm LabRoomRepository ở đây
        return args -> {
            // --- 1. Khởi tạo Phòng Lab ---
            if (labRepo.count() == 0) {
                labRepo.save(new LabRoom(null, "Phòng Lab 401", "Tầng 4 - Nhà A2", 40, true));
                labRepo.save(new LabRoom(null, "Phòng Lab 502", "Tầng 5 - Nhà A2", 30, true));
                labRepo.save(new LabRoom(null, "Phòng Thực hành IoT", "Tầng 2 - Nhà B1", 25, true));
                labRepo.save(new LabRoom(null, "Phòng Lab AI & Data", "Tầng 3 - Nhà A2", 20, true));
                System.out.println(">>> LabRooms initialized!");
            }

            // --- 2. Khởi tạo Khoa ---
            if (deptRepo.count() == 0) {
                deptRepo.save(new Department(null, "Công nghệ thông tin", "Phát triển phần mềm & AI"));
                deptRepo.save(new Department(null, "Điện tử viễn thông", "IoT & Chip bán dẫn"));
                deptRepo.save(new Department(null, "An toàn thông tin", "Bảo mật & Cryptography"));
            }

            // --- 3. Khởi tạo Thiết bị (Thêm nhiều mẫu mới) ---
            if (equipRepo.count() == 0) {
                List<Equipment> defaultEquips = Arrays.asList(
                        Equipment.builder()
                                .name("Kit Arduino Uno R3")
                                .description("Dành cho thực hành IoT cơ bản")
                                .quantity(50).status(true).createdAt(LocalDateTime.now()).updatedAt(LocalDateTime.now()).version(0).build(),

                        Equipment.builder()
                                .name("Raspberry Pi 4 (8GB RAM)")
                                .description("Máy tính nhúng cho các dự án Edge Computing")
                                .quantity(15).status(true).createdAt(LocalDateTime.now()).updatedAt(LocalDateTime.now()).version(0).build(),

                        Equipment.builder()
                                .name("Kính VR Oculus Quest 2")
                                .description("Thiết bị trải nghiệm thực tế ảo")
                                .quantity(10).status(true).createdAt(LocalDateTime.now()).updatedAt(LocalDateTime.now()).version(0).build(),

                        Equipment.builder()
                                .name("Kit ESP32 DevKit V1")
                                .description("Vi điều khiển có tích hợp WiFi/Bluetooth")
                                .quantity(100).status(true).createdAt(LocalDateTime.now()).updatedAt(LocalDateTime.now()).version(0).build(),

                        Equipment.builder()
                                .name("Cảm biến Lidar LD19")
                                .description("Dành cho robot tự hành dò đường")
                                .quantity(5).status(true).createdAt(LocalDateTime.now()).updatedAt(LocalDateTime.now()).version(0).build(),

                        Equipment.builder()
                                .name("NVIDIA Jetson Nano")
                                .description("Kit xử lý AI cho hệ thống nhúng")
                                .quantity(8).status(true).createdAt(LocalDateTime.now()).updatedAt(LocalDateTime.now()).version(0).build()
                );

                equipRepo.saveAll(defaultEquips);
                System.out.println(">>> More Equipments initialized!");
            }
        };
    }
}
