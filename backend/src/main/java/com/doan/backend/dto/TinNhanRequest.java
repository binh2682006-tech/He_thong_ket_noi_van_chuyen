package com.doan.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class TinNhanRequest {
    @NotNull(message = "Thiếu mã bài đăng")
    private Integer maBD;

    private Integer maBG;

    @NotNull(message = "Thiếu mã người nhận")
    private Integer maNguoiNhan;

    @NotBlank(message = "Nội dung tin nhắn không được để trống")
    private String noiDung;
}
