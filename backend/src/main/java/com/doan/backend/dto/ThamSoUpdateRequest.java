package com.doan.backend.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ThamSoUpdateRequest {
    @NotBlank(message = "Thiếu mã tham số")
    private String maTS;

    @NotNull(message = "Giá trị tham số không được trống")
    @DecimalMin(value = "0", message = "Giá trị tham số phải >= 0")
    private BigDecimal giaTri;

    private String ghiChu;
}
