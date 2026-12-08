package com.doan.backend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginRequest {
    @NotBlank(message = "Vui lòng nhập SĐT hoặc Email")
    private String sdtHoacEmail;

    @NotBlank(message = "Vui lòng nhập mật khẩu")
    private String matKhau;
}
