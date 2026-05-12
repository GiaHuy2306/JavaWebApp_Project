package com.project.repository;

import com.project.model.entity.MentoringSession;
import com.project.model.entity.enums.StatusMentor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

public interface MentoringSessionRepository extends JpaRepository<MentoringSession, Long> {
    List<MentoringSession> findAllByStatus(StatusMentor statusMentor);
    // Tìm lịch sử của sinh viên (CORE-07)
    List<MentoringSession> findAllByStudentUsernameOrderByStartDateDesc(String username);

    List<MentoringSession> findAllByLecturerUsernameAndStatusInOrderByStartDateDesc(String lecturer_username, Collection<StatusMentor> status);

    // Tìm các ca chờ duyệt của giảng viên (CORE-06)
//    List<MentoringSession> findAllByLecturerIdAndStatus(Long lecturerId, StatusMentor status);

    List<MentoringSession> findAllByLecturerUsernameAndStatus(String username, StatusMentor status);

    @Query("SELECT COUNT(s) > 0 FROM MentoringSession s " +
            "WHERE s.labRoom.id = :labRoomId " +
            "AND s.status IN :statuses " +
            "AND s.startDate < :newEnd " +
            "AND s.endDate > :newStart")
    boolean isLabBusy(@Param("labRoomId") Long labRoomId,
                      @Param("statuses") List<StatusMentor> statuses,
                      @Param("newStart") LocalDateTime newStart,
                      @Param("newEnd") LocalDateTime newEnd);

    @Query("""
        SELECT COUNT(m) > 0 
        FROM MentoringSession m 
        WHERE (m.lecturer.id = :lecturerId OR m.student.id = :studentId)
        AND m.status IN :activeStatuses
        AND m.startDate BETWEEN :bufferStart AND :bufferEnd
    """)
    boolean hasConflict(
            @Param("lecturerId") Long lecturerId,
            @Param("studentId") Long studentId,
            @Param("bufferStart") LocalDateTime bufferStart,
            @Param("bufferEnd") LocalDateTime bufferEnd,
            @Param("activeStatuses") List<StatusMentor> activeStatuses
    );

    @Query("SELECT s FROM MentoringSession s JOIN FETCH s.labRoom " +
            "WHERE s.student.username = :username ORDER BY s.startDate DESC")
    List<MentoringSession> findAllByStudentUsernameWithLab(@Param("username") String username);

    @Query("SELECT s FROM MentoringSession s JOIN FETCH s.labRoom " +
            "WHERE s.lecturer.username = :username AND s.status = :status")
    List<MentoringSession> findAllByLecturerWithLab(@Param("username") String username,
                                                    @Param("status") StatusMentor status);

    @Query("SELECT p.fullName, COUNT(s.id) " +
            "FROM MentoringSession s " +
            "JOIN User u ON s.lecturer.id = u.id " +
            "JOIN UserProfile p ON u.id = p.user.id " +
            "WHERE s.status = com.project.model.entity.enums.StatusMentor.COMPLETED " +
            "GROUP BY p.fullName ORDER BY COUNT(s.id) DESC")
    List<Object[]> getTop5Lecturers(Pageable pageable);

    // Thống kê tổng số thiết bị đang được mượn (status = BORROWING)
    @Query("SELECT SUM(d.quantity) " +
            "FROM BorrowingDetail d " +
            "JOIN d.borrowingRecord r " +
            "WHERE r.status = com.project.model.entity.enums.StatusBorrow.BORROWING")
    Long countTotalEquipmentsBorrowed();

    @Query("SELECT s.status, COUNT(s.id) FROM MentoringSession s WHERE s.lecturer.username = :username GROUP BY s.status")
    List<Object[]> countStatsByLecturer(@Param("username") String username);

    @Query("SELECT s.status, COUNT(s.id) FROM MentoringSession s WHERE s.student.username = :username GROUP BY s.status")
    List<Object[]> countStatsByStudent(@Param("username") String username);

    // Đếm số ca tư vấn theo trạng thái cho ADMIN
    @Query("SELECT COUNT(s) FROM MentoringSession s WHERE s.status = :status")
    Long countAllByStatus(@Param("status") StatusMentor status);

    // Đếm số giảng viên có ít nhất 1 ca tư vấn (Giảng viên đang hoạt động)
    @Query("SELECT COUNT(DISTINCT s.lecturer.id) FROM MentoringSession s")
    Long countActiveLecturers();

    @Query("SELECT s FROM MentoringSession s WHERE s.student.username = :username AND s.hasEquipment = true")
    List<MentoringSession> findSessionsWithEquipmentByStudent(@Param("username") String username);
}
