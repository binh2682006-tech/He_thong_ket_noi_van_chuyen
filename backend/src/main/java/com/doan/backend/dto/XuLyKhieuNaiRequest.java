package com.doan.backend.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class XuLyKhieuNaiRequest {
    @NotBlank(message = "Vui lòng chọn kết quả (Chấp nhận / Từ chối)")
    private String ketQua;

    @DecimalMin(value = "0", message = "Số tiền hoàn không được âm")
    private BigDecimal soTienHoan;

    private String ghiChuXL;
}
