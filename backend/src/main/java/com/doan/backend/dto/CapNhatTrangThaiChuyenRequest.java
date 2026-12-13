package com.doan.backend.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

import java.util.List;

@Data
public class CapNhatTrangThaiChuyenRequest {
    @Min(value = 1, message = "Bước trạng thái phải từ 1 đến 5")
    @Max(value = 5, message = "Bước trạng thái phải từ 1 đến 5")
    private Integer thuTuMucTieu;
    private String tinhTrangHang;
    private String moTaSuCo;
    private List<String> danhSachAnh;
}
