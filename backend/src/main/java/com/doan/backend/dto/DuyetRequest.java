package com.doan.backend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class DuyetRequest {
    @NotBlank(message = "Vui lòng chọn kết quả duyệt (Đã duyệt hoặc Từ chối)")
    private String ketQua;

    private String lyDoTuChoi;
}
