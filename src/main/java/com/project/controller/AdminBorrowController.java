package com.project.controller;

import com.project.model.entity.BorrowingDetail;
import com.project.model.entity.BorrowingRecord;
import com.project.model.entity.Equipment;
import com.project.model.entity.enums.StatusBorrow;
import com.project.repository.BorrowingRecordRepository;
import com.project.repository.EquipmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/admin/borrow")
public class AdminBorrowController {

    @Autowired
    private BorrowingRecordRepository borrowRepo;

    @Autowired
    private EquipmentRepository equipmentRepo;

    // Hiển thị danh sách các phiếu đang chờ Admin duyệt
    @GetMapping("/pending")
    public String listPending(Model model) {
        // Chỉ lấy các phiếu có trạng thái WAITING_ADMIN
        List<BorrowingRecord> pendingList = borrowRepo.findAllByStatus(StatusBorrow.WAITING_ADMIN);
        model.addAttribute("records", pendingList);
        return "admin/borrow-approval";
    }

    // Xử lý duyệt phiếu
    @PostMapping("/approve/{id}")
    public String approve(@PathVariable Long id) {
        BorrowingRecord record = borrowRepo.findById(id).orElseThrow();

        // Cập nhật trạng thái
        record.setStatus(StatusBorrow.APPROVED);

        // (Tùy chọn) Logic trừ số lượng trong kho thực tế ở đây
        for (BorrowingDetail detail : record.getDetails()) {
            Equipment eq = detail.getEquipment();
            eq.setQuantity(eq.getQuantity() - detail.getQuantity());
            equipmentRepo.save(eq);
        }

        borrowRepo.save(record);
        return "redirect:/admin/borrow/pending?success";
    }

    // Xử lý từ chối phiếu
    @PostMapping("/reject/{id}")
    public String reject(@PathVariable Long id) {
        BorrowingRecord record = borrowRepo.findById(id).orElseThrow();
        record.setStatus(StatusBorrow.REJECTED);
        borrowRepo.save(record);
        return "redirect:/admin/borrow/pending?rejected";
    }
}