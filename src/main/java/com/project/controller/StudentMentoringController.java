package com.project.controller;

import com.project.model.dto.BookingDTO;
import com.project.model.dto.LecturerDTO;
import com.project.model.entity.BorrowingRecord;
import com.project.model.entity.Lecturer;
import com.project.model.entity.MentoringSession;
import com.project.model.entity.User;
import com.project.model.entity.enums.Role;
import com.project.model.entity.enums.StatusMentor;
import com.project.repository.BorrowingRecordRepository;
import com.project.repository.LecturerRepository;
import com.project.repository.MentoringSessionRepository;
import com.project.repository.UserRepository;
import com.project.service.DepartmentService;
import com.project.service.MentoringService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.List;

@Controller
@RequestMapping("/student")
public class StudentMentoringController {
    @Autowired
    private MentoringService mentoringService;
    @Autowired
    private UserRepository userRepo; // Để tìm danh sách giảng viên
    @Autowired
    private MentoringSessionRepository sessionRepo;
    @Autowired
    private DepartmentService departmentService;
    @Autowired
    private LecturerRepository lecturerRepository;
    @Autowired
    private BorrowingRecordRepository borrowingRecordRepo;

    // CORE-07: Xem lịch sử
    @GetMapping("/history")
    public String history(Principal principal, Model model) {
        String username =  principal.getName();
        User student = userRepo.findByUsername(username).orElseThrow();
        model.addAttribute("sessions", mentoringService.getStudentHistory(student.getUsername()));

        List<BorrowingRecord> records = borrowingRecordRepo.findAllByStudentUsernameOrderByCreatedAtDesc(username);
        model.addAttribute("borrowRecords", records);
        return "student/history";
    }

    @PostMapping("sessions/cancel/{id}")
    public String cancel(Principal principal, @PathVariable("id") Long id, RedirectAttributes ra) {
        try {
            mentoringService.cancelSession(id, principal.getName());
            ra.addFlashAttribute("success", "Đã hủy lịch và giải phóng khung giờ tư vấn thành công.");
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/student/history";
    }

    // CORE-05: Trang đặt lịch
    @GetMapping("/booking")
    public String showBookingForm(Model model) {
        model.addAttribute("sessionDTO", new MentoringSession());
        model.addAttribute("lecturers", userRepo.findAllByRole(Role.LECTURER));
        model.addAttribute("departments", departmentService.findAll());
        model.addAttribute("bookingDTO", new BookingDTO());
        return "student/booking";
    }

    @PostMapping("/booking")
    public String processBooking(@Valid @ModelAttribute("bookingDTO") BookingDTO bookingDTO,
                                 BindingResult result,
                                 Principal principal,
                                 Model model) {

        if (result.hasErrors()) {
            prepareModel(model);
            return "student/booking";
        }

        try {
            // 2. Lấy thông tin từ database
            User student = userRepo.findByUsername(principal.getName())
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy sinh viên"));

            User lecturer = userRepo.findById(bookingDTO.getLecturerId())
                    .orElseThrow(() -> new RuntimeException("Giảng viên không tồn tại"));

            // 3. Map từ DTO sang Entity
            MentoringSession session = new MentoringSession();
            session.setStudent(student);
            session.setLecturer(lecturer);
            session.setStartDate(bookingDTO.getStartDate());
            session.setNote(bookingDTO.getNote());
            // Trạng thái PENDING sẽ được set bên trong Service

            // 4. Gọi Service xử lý (Bên trong này đã có logic check trùng 90p)
            mentoringService.createSession(session);

            return "redirect:/student/history?success";

        } catch (RuntimeException e) {
            // Nếu có lỗi (Xung đột lịch hoặc lỗi khác), đẩy thông báo ra giao diện
            result.rejectValue("startDate", "error.startDate", e.getMessage());
            prepareModel(model);
            return "student/booking";
        }
    }

    @GetMapping("/api/lecturers-by-dept")
    @ResponseBody
    public List<LecturerDTO> getLecturersByDept(@RequestParam("deptId") Long deptId){
        List<Lecturer> lecturers = lecturerRepository.findAllByDepartmentId(deptId);
        return lecturers.stream()
                .filter(l -> l.getUser() != null) // QUAN TRỌNG: Lọc bỏ các bản ghi Lecturer không có User
                .map(l -> new LecturerDTO(
                        l.getUser().getId(),
                        l.getUser().getUsername()
                )).toList();
    }

    private void prepareModel(Model model) {
        model.addAttribute("lecturers", userRepo.findAllByRole(Role.LECTURER));
        model.addAttribute("departments", departmentService.findAll());
    }
}
