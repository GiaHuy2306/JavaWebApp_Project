package com.project.service;

import com.project.model.dto.BookingDTO;
import com.project.model.dto.BorrowingDetailDTO;
import com.project.model.entity.*;
import com.project.model.entity.enums.StatusBorrow;
import com.project.model.entity.enums.StatusMentor;
import com.project.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Service
public class MentoringService {

    private final MentoringSessionRepository sessionRepo;
    private final AcademicEvaluationRepository evaluationRepo;
    private final BorrowingRecordRepository borrowRepo;
    private final EquipmentRepository equipmentRepo;
    private final LabRoomRepository labRoomRepo;

    public MentoringService(MentoringSessionRepository sessionRepo, AcademicEvaluationRepository evaluationRepo,
                            BorrowingRecordRepository borrowRepo, EquipmentRepository equipmentRepo,
                            LabRoomRepository labRoomRepo) {
        this.sessionRepo = sessionRepo;
        this.evaluationRepo = evaluationRepo;
        this.borrowRepo = borrowRepo;
        this.equipmentRepo = equipmentRepo;
        this.labRoomRepo = labRoomRepo;
    }

    // CORE-05: Đặt lịch - SỬA LẠI LOGIC CHECK TRÙNG (BỎ ENDDATE)
    public void createSession(MentoringSession session) {

        // 1. Tính toán khoảng đệm ± 90 phút quanh thời điểm bắt đầu
        LocalDateTime bufferStart = session.getStartDate().minusMinutes(90);
        LocalDateTime bufferEnd = session.getStartDate().plusMinutes(90);

        // 2. Chỉ kiểm tra xung đột với các ca đang hoạt động (Chờ duyệt hoặc Đang tư vấn)
        List<StatusMentor> activeStatuses = Arrays.asList(StatusMentor.PENDING, StatusMentor.CONFIRM);

        // 3. Gọi phương thức hasConflict mới từ repository
        boolean isOverlapping = sessionRepo.hasConflict(
                session.getLecturer().getId(),
                session.getStudent().getId(),
                bufferStart,
                bufferEnd,
                activeStatuses
        );

        if (isOverlapping) {
            throw new RuntimeException("Xung đột lịch! Giảng viên hoặc bạn đã có lịch (hoặc yêu cầu chờ duyệt) trong khoảng thời gian này (±90p).");
        }

        session.setStatus(StatusMentor.PENDING);
        sessionRepo.save(session);
    }

    // Kiểm tra xem phòng Lab có bị trùng lịch không
    public boolean isLabBusy(Long labRoomId, LocalDateTime start, LocalDateTime end) {
        // Các trạng thái được coi là đang chiếm giữ phòng
        List<StatusMentor> activeStatuses = Arrays.asList(StatusMentor.PENDING, StatusMentor.CONFIRM);

        // Tìm xem có ca nào dùng phòng này mà bị chồng lấn thời gian không
        return sessionRepo.isLabBusy(
                labRoomId,
                activeStatuses,
                end,   // Thời gian bắt đầu của ca cũ phải trước thời gian kết thúc của ca mới
                start  // Thời gian kết thúc của ca cũ phải sau thời gian bắt đầu của ca mới
        );
    }

    @Transactional
    public void cancelSession(Long sessionId, String currentUsername) {
        MentoringSession session = sessionRepo.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy ca tư vấn"));

        if (!session.getStudent().getUsername().equals(currentUsername)) {
            throw new RuntimeException("Bạn không có quyền hủy lịch này");
        }

        if (session.getStatus() == StatusMentor.COMPLETED || session.getStatus() == StatusMentor.CANCELLED){
            throw new RuntimeException("Lịch này đã được hoàn thành hoặc hủy trước đó");
        }

        LocalDateTime now = LocalDateTime.now();
        long hoursUntilStart = Duration.between(now, session.getStartDate()).toHours();

        if (hoursUntilStart < 24) {
            throw new RuntimeException("Bạn chỉ có thể hủy lịch trước giờ bắt đầu 24 tiếng.");
        }

        session.setStatus(StatusMentor.CANCELLED);
        releaseEquipmentStock(session);
        sessionRepo.save(session);

    }

    // Lấy lịch sử tư vấn
    public List<MentoringSession> getStudentHistory(String username) {
        return sessionRepo.findAllByStudentUsernameOrderByStartDateDesc(username);
    }

    // 1. Hàm Duyệt ca và Cấp thiết bị (PENDING -> CONFIRM)
    @Transactional
    public void approveAndAssignEquipment(Long sessionId, BookingDTO bookingDTO) {
        MentoringSession session = sessionRepo.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy ca tư vấn"));

        if (bookingDTO.getLabRoomId() != null && bookingDTO.getLabRoomId() != 0){
            LabRoom room = labRoomRepo.findById(bookingDTO.getLabRoomId()).orElseThrow(
                    () -> new RuntimeException("Không tìm thấy phòng Lab")
            );
            session.setLabRoom(room);
        }else {
            throw new RuntimeException("Giảng viên phải chọn phòng Lab");
        }

        session.setStatus(StatusMentor.CONFIRM);
        sessionRepo.save(session);

        // 1. Kiểm tra xem có dòng nào thực sự mượn đồ không (> 0)
        boolean hasItems = bookingDTO.getDetails() != null &&
                bookingDTO.getDetails().stream()
                        .anyMatch(d -> d.getEquipmentId() != null && d.getQuantity() != null && d.getQuantity() > 0);

        if (hasItems) {
            BorrowingRecord record = new BorrowingRecord();
            record.setStudent(session.getStudent());
            record.setMentoringSession(session); // Fix lỗi (Không rõ nguồn)
            record.setStatus(StatusBorrow.WAITING_ADMIN);
            record.setCreatedAt(LocalDateTime.now());

            // Lưu record trước để lấy ID cho details
            BorrowingRecord savedRecord = borrowRepo.save(record);

            for (BorrowingDetailDTO d : bookingDTO.getDetails()) {
                // CHỈ LƯU VÀO DB NẾU: Có ID thiết bị VÀ số lượng > 0
                if (d.getEquipmentId() != null && d.getQuantity() != null && d.getQuantity() > 0) {
                    Equipment equipment = equipmentRepo.findById(d.getEquipmentId())
                            .orElseThrow(() -> new RuntimeException("Thiết bị không tồn tại"));

                    BorrowingDetail detail = new BorrowingDetail();
                    detail.setBorrowingRecord(savedRecord);
                    detail.setEquipment(equipment);
                    detail.setQuantity(d.getQuantity());

                    // Lưu vào database (Sử dụng detailRepo nếu bạn đã tạo, hoặc thêm vào list details của record)
                    // Nếu dùng CascadeType.ALL ở Entity BorrowingRecord:
                    savedRecord.getDetails().add(detail);
                }
            }
            borrowRepo.save(savedRecord);
        }
    }

    // 2. Hàm Kết thúc tư vấn và Lưu đánh giá (CONFIRM -> COMPLETED)
    @Transactional
    public void completeSessionOnly(Long sessionId, String feedback, Double score) {
        MentoringSession session = sessionRepo.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy ca tư vấn"));

        // Lưu đánh giá học thuật (Lưu ý dùng Builder hoặc Constructor tùy vào Entity của bạn)
        AcademicEvaluation eval = new AcademicEvaluation();
        eval.setMentoringSession(session);
        eval.setComment(feedback);
        eval.setLecturer(session.getLecturer());
        eval.setCreatedAt(LocalDateTime.now());
        eval.setUpdatedAt(LocalDateTime.now());
        eval.setScore(score != null ? score : 0.0);

        evaluationRepo.save(eval);

        if (session.getLabRoom() != null){
            LabRoom room = session.getLabRoom();
            room.setActive(true);
            labRoomRepo.save(room);
        }

        borrowRepo.findByMentoringSession(session).ifPresent(record -> {
            if (record.getStatus() != StatusBorrow.RETURN && record.getStatus() != StatusBorrow.REJECTED) {

                for (BorrowingDetail detail : record.getDetails()) {
                    equipmentRepo.restoreStock(detail.getEquipment().getId(), detail.getQuantity());
                }

                record.setStatus(StatusBorrow.RETURN);
                record.setUpdatedAt(LocalDateTime.now());
                borrowRepo.save(record);
            }
        });

        // Chuyển sang COMPLETED (Kết thúc quy trình)
        session.setStatus(StatusMentor.COMPLETED);
        sessionRepo.save(session);
    }

    @Transactional
    public void adminApproveLabRoom(Long sessionId) {
        MentoringSession session = sessionRepo.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy ca tư vấn"));

        if (session.getLabRoom() != null) {
            LabRoom room = session.getLabRoom();

            // Chuyển trạng thái phòng sang false (đang bị chiếm dụng)
            room.setActive(false);
            labRoomRepo.save(room);
        }
    }

    @Transactional
    public void cancelSessionByLecturer(Long sessionId, String lecturerUsername) {
        MentoringSession session = sessionRepo.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy ca tư vấn"));

        if (!session.getLecturer().getUsername().equals(lecturerUsername)) {
            throw new RuntimeException("Bạn không có quyền hủy lịch này");
        }

        session.setStatus(StatusMentor.CANCELLED);
        session.setNote("Giảng viên đã hủy lịch vào lúc: " + LocalDateTime.now());

        releaseEquipmentStock(session);

        sessionRepo.save(session);
    }

    @Transactional
    public void releaseEquipmentStock(MentoringSession session) {
        // Tìm phiếu mượn thông qua session
        // (Sử dụng borrowRepo để tìm vì quan hệ là OneToOne)
        borrowRepo.findByMentoringSession(session).ifPresent(record -> {
            // Chỉ hoàn kho nếu phiếu chưa bị hủy trước đó và không phải đang chờ Admin duyệt (nếu lúc duyệt mới trừ kho)
            // Lưu ý: Tùy vào logic của bạn là Trừ kho lúc ĐẶT hay lúc DUYỆT.
            // Giả sử bạn trừ kho ngay khi tạo phiếu mượn:

            if (record.getStatus() != StatusBorrow.REJECTED) { // Hoặc trạng thái tương ứng
                for (BorrowingDetail detail : record.getDetails()) {
                    equipmentRepo.restoreStock(detail.getEquipment().getId(), detail.getQuantity());
                }
                record.setStatus(StatusBorrow.REJECTED);
                borrowRepo.save(record);
            }
        });
    }
}