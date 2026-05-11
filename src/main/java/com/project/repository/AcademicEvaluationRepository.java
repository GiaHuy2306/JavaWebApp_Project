package com.project.repository;
import com.project.model.entity.AcademicEvaluation;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface AcademicEvaluationRepository extends JpaRepository<AcademicEvaluation, Long> {
    Optional<AcademicEvaluation> findByMentoringSessionId(Long sessionId);
}