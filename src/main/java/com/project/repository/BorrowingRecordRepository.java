package com.project.repository;

import com.project.model.entity.BorrowingRecord;
import com.project.model.entity.MentoringSession;
import com.project.model.entity.enums.StatusBorrow;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface BorrowingRecordRepository extends JpaRepository<BorrowingRecord, Long> {

    List<BorrowingRecord> findAllByStudentUsernameOrderByCreatedAtDesc(String username);

    List<BorrowingRecord> findAllByStatus(StatusBorrow status);

    Optional<BorrowingRecord> findByMentoringSession(MentoringSession session);
}