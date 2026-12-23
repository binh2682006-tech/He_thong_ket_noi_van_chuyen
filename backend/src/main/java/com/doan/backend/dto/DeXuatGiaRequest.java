package com.doan.backend.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class DeXuatGiaRequest {
    private Integer maBD;
    private Integer maBG;
    private Integer maNguoiNhan;
    private BigDecimal giaMoi;
    private String ghiChu;
}
