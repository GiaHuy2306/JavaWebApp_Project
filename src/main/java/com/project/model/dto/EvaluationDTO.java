package com.project.model.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import java.util.List;

@Data
public class EvaluationDTO {

    @NotBlank(message = "Vui lòng nhập nhận xét năng lực & Giải pháp")
    @Size(min = 10, message = "Nhận xét không được tối thiểu là 10 ký tự")
    private String feedback;
    private List<Long> equipmentIds; // Danh sách ID thiết bị giảng viên chọn cấp cho SV
    @NotNull(message = "Vui lòng chọn số lượng thiết bị")
    private List<Integer> quantities; // Số lượng tương ứng
}