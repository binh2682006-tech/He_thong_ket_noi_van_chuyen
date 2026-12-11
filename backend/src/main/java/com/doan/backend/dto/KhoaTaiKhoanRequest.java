package com.doan.backend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class KhoaTaiKhoanRequest {
    @NotBlank(message = "Trạng thái phải là 'Hoạt động' hoặc 'Bị khóa'")
    private String trangThai;

    private String lyDoKhoa;
}
