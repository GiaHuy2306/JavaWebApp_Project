package com.project.model.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "academic_evaluations")
@Builder
public class AcademicEvaluation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "mentoring_session_id")
    private MentoringSession mentoringSession;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lecturer_id")
    private User lecturer;

    private Double score;

    @Column(columnDefinition = "TEXT")
    private String comment;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
