package com.project.model.dto;

import com.project.validation.ValidSessionTime;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import java.util.List;

@Data
@ValidSessionTime
public class BookingDTO {
    @NotNull(message = "Vui lòng chọn giảng viên")
    private Long lecturerId;

    @NotNull(message = "Vui lòng chọn khoa")
    private Long departmentId;

    @NotNull(message = "Vui lòng chọn thời gian bắt đầu")
    @Future(message = "Thời gian bắt đầu phải ở tương lai")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime startDate;

    private LocalDateTime endDate;

    private List<BorrowingDetailDTO> details;

    private Long labRoomId;

    private String note;
}