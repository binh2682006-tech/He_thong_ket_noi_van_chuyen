package com.doan.backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "XE")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Xe {
    @Id
    @Column(name = "BienSo", length = 20)
    private String bienSo;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "MaTX", nullable = false)
    private TaiXe taiXe;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "MaLoaiXe", nullable = false)
    private LoaiXe loaiXe;

    @Column(name = "TaiTrongKg", nullable = false, precision = 10, scale = 2)
    private BigDecimal taiTrongKg;

    @Column(name = "KichThuoc", length = 100)
    private String kichThuoc;

    @Column(name = "HanDangKiem")
    private LocalDate hanDangKiem;

    @Column(name = "HanBaoHiem", nullable = false)
    private LocalDate hanBaoHiem;
}
