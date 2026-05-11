package com.project.repository;

import com.project.model.entity.BorrowingRecord;
import com.project.model.entity.enums.StatusBorrow;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface BorrowingRecordRepository extends JpaRepository<BorrowingRecord, Long> {
    // Tìm tất cả phiếu mượn của một sinh viên cụ thể
    List<BorrowingRecord> findAllByStudentId(Long studentId);

    // Tìm các phiếu mượn dựa trên ID của bản đánh giá học thuật
    List<BorrowingRecord> findByAcademicEvaluationId(Long evaluationId);

    List<BorrowingRecord> findAllByStudentUsernameOrderByCreatedAtDesc(String username);

    List<BorrowingRecord> findAllByStatus(StatusBorrow status);
}