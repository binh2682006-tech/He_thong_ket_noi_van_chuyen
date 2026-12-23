package com.doan.backend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class GiayToRequest {
    private String bienSo;

    @NotBlank(message = "Vui lòng nhập loại giấy tờ")
    private String loaiGT;

    @NotBlank(message = "Vui lòng cung cấp đường dẫn tệp giấy tờ")
    private String duongDan;

    /** Khi nộp kèm nhiều ảnh trong cùng Form 1 / Form 2 để tránh spam thông báo Admin. */
    private Boolean boQuaThongBao;
}
