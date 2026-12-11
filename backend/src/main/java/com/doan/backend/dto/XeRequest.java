package com.doan.backend.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class XeRequest {
    @NotBlank(message = "Biển số xe không được để trống")
    private String bienSo;

    @NotNull(message = "Vui lòng chọn loại xe")
    private Integer maLoaiXe;

    @NotNull(message = "Vui lòng nhập tải trọng (kg)")
    @Positive(message = "Tải trọng xe phải lớn hơn 0 kg")
    private BigDecimal taiTrongKg;

    private String kichThuoc;

    private LocalDate hanDangKiem;

    @NotNull(message = "Vui lòng nhập hạn bảo hiểm")
    @Future(message = "Bảo hiểm xe phải còn hạn")
    private LocalDate hanBaoHiem;
}
