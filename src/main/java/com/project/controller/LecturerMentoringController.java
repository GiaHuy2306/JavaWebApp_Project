    package com.project.controller;

    import com.project.model.dto.BookingDTO;
    import com.project.model.dto.BorrowingDetailDTO;
    import com.project.model.dto.EvaluationDTO;
    import com.project.model.entity.BorrowingDetail;
    import com.project.model.entity.Equipment;
    import com.project.model.entity.MentoringSession;
    import com.project.model.entity.enums.StatusMentor;
    import com.project.repository.EquipmentRepository;
    import com.project.repository.LabRoomRepository;
    import com.project.repository.MentoringSessionRepository;
    import com.project.service.MentoringService;
    import jakarta.validation.Valid;
    import org.springframework.stereotype.Controller;
    import org.springframework.ui.Model;
    import org.springframework.validation.BindingResult;
    import org.springframework.web.bind.annotation.*;
    import org.springframework.web.servlet.mvc.support.RedirectAttributes;

    import java.security.Principal;
    import java.util.ArrayList;
    import java.util.Arrays;
    import java.util.List;

    @Controller
    @RequestMapping("/lecturer")
    public class LecturerMentoringController {

        private final MentoringSessionRepository sessionRepo;
        private final MentoringService mentoringService;
        private final EquipmentRepository equipmentRepo;
        private final LabRoomRepository labRoomRepo;

        public LecturerMentoringController(MentoringSessionRepository sessionRepo,
                                           MentoringService mentoringService,
                                           EquipmentRepository equipmentRepo,
                                           LabRoomRepository labRoomRepo) {
            this.sessionRepo = sessionRepo;
            this.mentoringService = mentoringService;
            this.equipmentRepo = equipmentRepo;
            this.labRoomRepo = labRoomRepo;
        }

        private void prepareApproveModel(Long id, Model model) {
            MentoringSession session = sessionRepo.findById(id)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy ca tư vấn"));
            model.addAttribute("mentoringSession", session);
            model.addAttribute("equipments", equipmentRepo.findAll());
            model.addAttribute("labRooms", labRoomRepo.findAllByActiveTrue());
        }

        // 1. Xem danh sách ca đang chờ duyệt (PENDING)
        @GetMapping("/sessions")
        public String listPending(Model model, Principal principal) {
            model.addAttribute("sessions", sessionRepo.findAllByLecturerUsernameAndStatus(principal.getName(), StatusMentor.PENDING));
            return "lecturer/session-list";
        }

        @GetMapping("/approve/{id}")
        public String showApproveForm(@PathVariable("id") Long id, Model model) {
            MentoringSession session = sessionRepo.findById(id)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy ca tư vấn"));

            if (session.getStatus() != StatusMentor.PENDING) {
                return "redirect:/lecturer/sessions?error=already_processed";
            }

            List<Equipment> equipments = equipmentRepo.findAll();

            BookingDTO bookingDTO = new BookingDTO();
            List<BorrowingDetailDTO> details = new ArrayList<>();

            for (var eq: equipments){
                BorrowingDetailDTO detail = new BorrowingDetailDTO();
                detail.setEquipmentId(eq.getId());
                detail.setQuantity(0);
                details.add(detail);
            }

            bookingDTO.setDetails(details);

            // Tạo một DTO trống để map với Form (giả sử bạn dùng BookingDTO chứa List<DetailDTO>)
            model.addAttribute("bookingDTO", bookingDTO);
            model.addAttribute("equipments", equipments);
            model.addAttribute("mentoringSession", session);
            prepareApproveModel(id, model);
            return "lecturer/approve-form";
        }

        @PostMapping("/approve/{id}")
        public String processApprove(@PathVariable("id") Long id,
                                     @ModelAttribute("bookingDTO") BookingDTO bookingDTO,
                                     BindingResult result,
                                     Model model) {

            if (bookingDTO.getLabRoomId() == null || bookingDTO.getLabRoomId() == 0) {
                result.rejectValue("labRoomId", "error.labRoom", "Giảng viên phải chọn phòng Lab");
            }

            if (bookingDTO.getDetails() != null) {
                for (int i = 0; i < bookingDTO.getDetails().size(); i++) {
                    var detail = bookingDTO.getDetails().get(i);

                    // CHỈ VALIDATE KHI: Có chọn thiết bị VÀ số lượng nhập > 0
                    if (detail.getEquipmentId() != null && detail.getQuantity() != null && detail.getQuantity() > 0) {
                        var eq = equipmentRepo.findById(detail.getEquipmentId()).orElse(null);
                        if (eq != null && detail.getQuantity() > eq.getQuantity()) {
                            result.rejectValue("details[" + i + "].quantity", "error.stock",
                                    "Kho chỉ còn " + eq.getQuantity() + " chiếc");
                        }
                    }
                }
            }

            if (result.hasErrors()) {
                prepareApproveModel(id, model);
                return "lecturer/approve-form";
            }

            mentoringService.approveAndAssignEquipment(id, bookingDTO);
            return "redirect:/lecturer/sessions?success_approved";
        }

        // 3. Xem các ca đã xác nhận để chuẩn bị đánh giá (CONFIRM)
        @GetMapping("/confirmed-sessions")
        public String listConfirmed(Model model, Principal principal) {
            model.addAttribute("sessions", sessionRepo.findAllByLecturerUsernameAndStatus(principal.getName(), StatusMentor.CONFIRM));
            return "lecturer/confirmed-list";
        }

        // 4. Trang nhập đánh giá (Chỉ dành cho ca đã CONFIRM)
        @GetMapping("/evaluate/{id}")
        public String showEvalForm(@PathVariable("id") Long id, Model model) {
            MentoringSession session = sessionRepo.findById(id).orElseThrow();

            // Bảo vệ: Chỉ cho đánh giá ca đã được duyệt (CONFIRM)
            if (session.getStatus() != StatusMentor.CONFIRM) {
                return "redirect:/lecturer/confirmed-sessions?error=not_confirmed";
            }

            model.addAttribute("sessionId", id);
            model.addAttribute("evalDTO", new EvaluationDTO());
            model.addAttribute("equipments", equipmentRepo.findAll());
            return "lecturer/evaluate-form";
        }

        @PostMapping("/evaluate/{id}")
        public String processEval(@PathVariable("id") Long id,
                                  @RequestParam("feedback") String feedback,
                                  @RequestParam(value = "score", defaultValue = "0") Double score) {

            mentoringService.completeSessionOnly(id, feedback, score);

            return "redirect:/lecturer/confirmed-sessions?completed";
        }

        @GetMapping("/history")
        public String showHistory(Model model, Principal principal) {
            String username = principal.getName();

            List<StatusMentor> endStatuses = Arrays.asList(StatusMentor.COMPLETED, StatusMentor.CANCELLED);

            List<MentoringSession> historySessions = sessionRepo.findAllByLecturerUsernameAndStatusInOrderByStartDateDesc(username, endStatuses);
            model.addAttribute("historySessions", historySessions);
            return "lecturer/history";
        }

        @PostMapping("/sessions/cancel/{id}")
        public String lecturerCancel(@PathVariable Long id, Principal principal, RedirectAttributes ra) {
            try {
                // Gọi service xử lý hủy
                mentoringService.cancelSessionByLecturer(id, principal.getName());
                ra.addFlashAttribute("success", "Đã hủy lịch tư vấn và thông báo tới sinh viên.");
            } catch (Exception e) {
                ra.addFlashAttribute("error", "Lỗi: " + e.getMessage());
            }
            return "redirect:/lecturer/home";
        }
    }