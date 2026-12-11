package com.doan.backend.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDate;

@Data
public class TaiXeProfileRequest {
    @NotNull(message = "Vui lòng nhập ngày sinh")
    @Past(message = "Ngày sinh phải ở trong quá khứ")
    private LocalDate ngaySinh;

    @NotBlank(message = "Vui lòng nhập CCCD")
    @Pattern(regexp = "^[0-9]{12}$", message = "CCCD phải gồm đúng 12 chữ số")
    private String cccd;

    @NotBlank(message = "Vui lòng nhập số GPLX")
    private String soGPLX;

    @NotBlank(message = "Vui lòng chọn hạng GPLX")
    private String maHang;

    @NotNull(message = "Vui lòng nhập ngày hết hạn GPLX")
    @Future(message = "GPLX phải còn thời hạn sử dụng")
    private LocalDate ngayHetHanGPLX;
}
