package com.doan.backend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class OtpSendRequest {
    @NotBlank(message = "Vui lòng nhập SĐT hoặc Email")
    private String sdtHoacEmail;

    @NotBlank(message = "Thiếu mục đích OTP (DANG_KY / QUEN_MAT_KHAU)")
    private String mucDich;
}
