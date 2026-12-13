package com.doan.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class RutTienRequest {
    @NotNull(message = "Vui lòng chọn ngân hàng")
    private Integer maNH;

    @NotBlank(message = "Vui lòng nhập số tài khoản")
    @Pattern(regexp = "^[0-9]{8,20}$", message = "Số tài khoản phải gồm 8-20 chữ số")
    private String soTaiKhoan;

    @NotBlank(message = "Vui lòng nhập tên chủ tài khoản")
    @Size(min = 2, max = 100, message = "Tên chủ tài khoản phải có từ 2 đến 100 ký tự")
    @Pattern(regexp = "^[\\p{L}]+(?:\\s[\\p{L}]+)*$", message = "Tên chủ tài khoản chỉ gồm chữ cái và khoảng trắng")
    private String tenChuTK;

    @NotNull(message = "Vui lòng nhập số tiền rút")
    @Positive(message = "Số tiền rút phải lớn hơn 0")
    private BigDecimal soTien;

    // Gộp khoảng trắng liên tiếp và cắt đầu/cuối trước khi validate.
    public void setTenChuTK(String tenChuTK) {
        this.tenChuTK = tenChuTK == null ? null : tenChuTK.trim().replaceAll("\\s+", " ");
    }
}
