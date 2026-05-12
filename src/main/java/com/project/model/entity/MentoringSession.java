package com.project.model.entity;

import com.project.model.entity.enums.StatusMentor;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "mentoring_sessions")
public class MentoringSession {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id")
    private User student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lecturer_id")
    private User lecturer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id")
    private Department department;

    @OneToOne(mappedBy = "mentoringSession", cascade = CascadeType.ALL)
    @JoinColumn(name = "academic_evaluation_id")
    private AcademicEvaluation academicEvaluation;

    @OneToOne(mappedBy = "mentoringSession", cascade = CascadeType.ALL)
    @JoinColumn(name = "borrowing_record_id")
    private BorrowingRecord borrowingRecord;

    private Boolean hasEquipment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lab_room_id")
    private LabRoom labRoom;

    @NotNull(message = "Phải nhập ngày bắt đầu")
    private LocalDateTime startDate;
    private LocalDateTime endDate;

    @Enumerated(EnumType.STRING)
    private StatusMentor status;

    private String note;
}
