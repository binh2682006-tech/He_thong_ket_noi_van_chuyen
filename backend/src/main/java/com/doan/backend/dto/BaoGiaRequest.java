package com.doan.backend.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class BaoGiaRequest {
    @NotNull(message = "Thiếu mã bài đăng")
    private Integer maBD;

    @NotBlank(message = "Vui lòng chọn biển số xe")
    private String bienSo;

    @NotNull(message = "Vui lòng nhập giá báo")
    @Positive(message = "Giá báo phải lớn hơn 0")
    private BigDecimal giaBao;

    @NotNull(message = "Vui lòng nhập thời gian lấy dự kiến")
    @Future(message = "Thời gian lấy dự kiến phải ở tương lai")
    private LocalDateTime tgLayDuKien;

    @NotNull(message = "Vui lòng nhập thời gian giao dự kiến")
    @Future(message = "Thời gian giao dự kiến phải ở tương lai")
    private LocalDateTime tgGiaoDuKien;

    private String ghiChu;
}
