package com.doan.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class RutTienRequest {
    @NotNull(message = "Vui lòng chọn ngân hàng")
    private Integer maNH;

    @NotBlank(message = "Vui lòng nhập số tài khoản")
    private String soTaiKhoan;

    @NotBlank(message = "Vui lòng nhập tên chủ tài khoản")
    private String tenChuTK;

    @NotNull(message = "Vui lòng nhập số tiền rút")
    @Positive(message = "Số tiền rút phải lớn hơn 0")
    private BigDecimal soTien;
}
