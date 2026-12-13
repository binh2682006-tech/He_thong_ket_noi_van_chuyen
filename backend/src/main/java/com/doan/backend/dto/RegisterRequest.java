package com.doan.backend.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class RegisterRequest {
    @NotNull(message = "Phải chọn loại tài khoản (1: Khách hàng, 2: Tài xế)")
    private Integer maNhom;

    @NotBlank(message = "Họ tên không được để trống")
    @Size(min = 2, max = 100, message = "Họ tên phải có từ 2 đến 100 ký tự")
    @Pattern(regexp = "^[\\p{L}]+(?:\\s[\\p{L}]+)*$", message = "Họ tên chỉ gồm chữ cái và khoảng trắng")
    private String hoTen;

    // Gộp khoảng trắng liên tiếp và cắt đầu/cuối trước khi validate.
    public void setHoTen(String hoTen) {
        this.hoTen = hoTen == null ? null : hoTen.trim().replaceAll("\\s+", " ");
    }

    @NotBlank(message = "SĐT không được để trống")
    @Pattern(regexp = "^[0-9]{10}$", message = "SĐT phải gồm đúng 10 chữ số")
    private String sdt;

    @NotBlank(message = "Email không được để trống")
    @Email(message = "Email không đúng định dạng")
    private String email;

    @NotBlank(message = "Mật khẩu không được để trống")
    @Pattern(
            regexp = "^(?=.*[A-Za-z])(?=.*\\d).{8,}$",
            message = "Mật khẩu tối thiểu 8 ký tự, phải bao gồm cả chữ cái và chữ số"
    )
    private String matKhau;

    @Size(max = 255, message = "Địa chỉ tối đa 255 ký tự")
    private String diaChi;
}
