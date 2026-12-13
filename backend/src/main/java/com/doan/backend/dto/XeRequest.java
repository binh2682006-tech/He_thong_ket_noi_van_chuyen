package com.doan.backend.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class XeRequest {
    @NotBlank(message = "Biển số xe không được để trống")
    @Pattern(regexp = "^[0-9]{2}[A-Za-z0-9]{1,3}[- .]?[0-9]{3,5}(\\.[0-9]{2})?$",
            message = "Biển số xe không đúng định dạng (ví dụ: 59X1-99999, 51F-123.45)")
    private String bienSo;

    @NotNull(message = "Vui lòng chọn loại xe")
    private Integer maLoaiXe;

    @NotNull(message = "Vui lòng nhập tải trọng (kg)")
    @Positive(message = "Tải trọng xe phải lớn hơn 0 kg")
    private BigDecimal taiTrongKg;

    private String kichThuoc;

    @Future(message = "Đăng kiểm xe phải còn hạn sử dụng")
    private LocalDate hanDangKiem;

    @NotNull(message = "Vui lòng nhập hạn bảo hiểm")
    @Future(message = "Bảo hiểm xe phải còn hạn")
    private LocalDate hanBaoHiem;
}
