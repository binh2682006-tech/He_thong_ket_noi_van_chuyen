package com.doan.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BaoCaoResponse {
    private LocalDate tuNgay;
    private LocalDate denNgay;
    private long tongBaiDang;
    private long tongChuyenHoanThanh;
    private long tongHuyChuyen;
    private long tongKhieuNai;
    private BigDecimal tongDoanhThuCuoc;
    private BigDecimal tongHoaHong;
    private BigDecimal tongGiaiNgan;
    private BigDecimal tongHoanTien;
}
