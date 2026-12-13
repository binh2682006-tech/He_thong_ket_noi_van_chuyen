package com.doan.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateProfileRequest {
    @NotBlank(message = "Họ tên không được để trống")
    @Size(min = 2, max = 100, message = "Họ tên phải có từ 2 đến 100 ký tự")
    @Pattern(regexp = "^[\\p{L}]+(?:\\s[\\p{L}]+)*$", message = "Họ tên chỉ gồm chữ cái và khoảng trắng")
    private String hoTen;

    private String diaChi;
    private String avatar;

    // Gộp khoảng trắng liên tiếp và cắt đầu/cuối trước khi validate.
    public void setHoTen(String hoTen) {
        this.hoTen = hoTen == null ? null : hoTen.trim().replaceAll("\\s+", " ");
    }
}
