package com.doan.backend.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class BanTinFilterRequest {
    private String khuVuc;
    private String tuKhoa;
    private Integer maLoaiXe;
    private Integer maLoaiHang;
    private Boolean giaoNhanh;
    private LocalDate tuNgay;
    private LocalDate denNgay;
}
