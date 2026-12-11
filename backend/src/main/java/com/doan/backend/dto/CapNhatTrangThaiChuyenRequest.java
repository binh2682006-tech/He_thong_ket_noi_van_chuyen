package com.doan.backend.dto;

import lombok.Data;

import java.util.List;

@Data
public class CapNhatTrangThaiChuyenRequest {
    private Integer thuTuMucTieu;
    private String tinhTrangHang;
    private String moTaSuCo;
    private List<String> danhSachAnh;
}
