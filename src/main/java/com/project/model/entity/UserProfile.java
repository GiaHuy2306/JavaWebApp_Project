package com.project.model.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDate;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "user_profiles")
@Builder
public class UserProfile {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "user_id", unique = true)
    private User user;

    @NotBlank(message = "Tên không được trống")
    private String fullName;

    @NotBlank(message = "Số điện thoại không được trống")
    @Size(min = 10, max = 11, message = "Số điện thoại phải có 10-11 số")
    private String phone;
    private LocalDate dateOfBirth;
    private String address;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id")
    private Department department;
    private String avatar;
}
