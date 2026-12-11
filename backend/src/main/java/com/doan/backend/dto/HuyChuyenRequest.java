package com.doan.backend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class HuyChuyenRequest {
    @NotBlank(message = "Vui lòng nhập lý do hủy chuyến")
    private String lyDo;
}
