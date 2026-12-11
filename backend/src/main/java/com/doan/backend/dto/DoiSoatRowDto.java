package com.doan.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DoiSoatRowDto {
    private Integer maGD;
    private Integer maChuyen;
    private String maGDCong;
    private BigDecimal soTienHeThong;
    private BigDecimal soTienCongThanhToan;
    private BigDecimal hoaHong;
    private BigDecimal tienGiaiNgan;
    private String trangThai;
    private BigDecimal chenhLech;
}
