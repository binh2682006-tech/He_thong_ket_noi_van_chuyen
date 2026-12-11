package com.doan.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class OtpVerifyRequest {
    @NotBlank(message = "Vui lòng nhập SĐT hoặc Email")
    private String sdtHoacEmail;

    @NotBlank(message = "Vui lòng nhập mã OTP")
    @Pattern(regexp = "^[0-9]{6}$", message = "Mã OTP phải gồm đúng 6 chữ số")
    private String maXacThuc;

    @NotBlank(message = "Thiếu mục đích OTP")
    private String mucDich;
}
