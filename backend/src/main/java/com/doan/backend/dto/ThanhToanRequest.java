package com.doan.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ThanhToanRequest {
    @NotNull(message = "Thiếu mã chuyến")
    private Integer maChuyen;

    @NotBlank(message = "Vui lòng chọn phương thức thanh toán (VNPay/MoMo/QR)")
    private String phuongThuc;

    private Boolean moPhongThatBai = false;
}
