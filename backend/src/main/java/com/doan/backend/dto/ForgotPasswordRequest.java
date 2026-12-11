package com.doan.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class ForgotPasswordRequest {
    @NotBlank(message = "Vui lòng nhập SĐT hoặc Email")
    private String sdtHoacEmail;

    @NotBlank(message = "Vui lòng nhập mã OTP")
    @Pattern(regexp = "^[0-9]{6}$", message = "Mã OTP phải gồm đúng 6 chữ số")
    private String maXacThuc;

    @NotBlank(message = "Vui lòng nhập mật khẩu mới")
    @Pattern(
            regexp = "^(?=.*[A-Za-z])(?=.*\\d).{8,}$",
            message = "Mật khẩu mới tối thiểu 8 ký tự, gồm cả chữ cái và chữ số"
    )
    private String matKhauMoi;
}
