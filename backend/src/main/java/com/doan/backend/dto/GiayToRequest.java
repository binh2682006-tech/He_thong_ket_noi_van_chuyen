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
}
