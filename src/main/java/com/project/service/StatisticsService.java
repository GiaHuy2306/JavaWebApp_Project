package com.project.service;

import com.project.model.entity.enums.StatusMentor;
import com.project.repository.MentoringSessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StatisticsService {
    private final MentoringSessionRepository sessionRepo;

    // Admin: Top 5 Lecturer
    public Map<String, Long> getTop5LecturerStats() {
        return sessionRepo.getTop5Lecturers(PageRequest.of(0, 5)).stream()
                .collect(Collectors.toMap(
                        row -> (String) row[0],
                        row -> (Long) row[1]
                ));
    }

    // Admin: Tổng thiết bị đang mượn
    public Long getTotalBorrowed() {
        Long count = sessionRepo.countTotalEquipmentsBorrowed();
        return count != null ? count : 0L;
    }

    // Lecturer & Student: Thống kê trạng thái
    public Map<String, Long> getUserSessionStats(String username, boolean isLecturer) {
        List<Object[]> results = isLecturer ?
                sessionRepo.countStatsByLecturer(username) :
                sessionRepo.countStatsByStudent(username);

        return results.stream().collect(Collectors.toMap(
                row -> row[0].toString(),
                row -> (Long) row[1]
        ));
    }

    public Map<String, Object> getAdminDashboardMetrics() {
        Map<String, Object> metrics = new HashMap<>();

        Long borrowed = sessionRepo.countTotalEquipmentsBorrowed();
        metrics.put("totalBorrowed", borrowed != null ? borrowed : 0L);

        // Lấy số ca tư vấn đang chờ (PENDING)
        metrics.put("pendingSessions", sessionRepo.countAllByStatus(StatusMentor.PENDING));

        // Lấy số lượng giảng viên
        metrics.put("activeLecturers", sessionRepo.countActiveLecturers());
        return metrics;
    }
}
