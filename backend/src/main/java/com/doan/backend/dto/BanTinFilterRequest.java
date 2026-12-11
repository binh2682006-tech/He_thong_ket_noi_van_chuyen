package com.doan.backend.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class BanTinFilterRequest {
    private String khuVuc;
    private Integer maLoaiXe;
    private Boolean giaoNhanh;
    private LocalDate tuNgay;
    private LocalDate denNgay;
}
