package com.doan.backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "KHIEUNAI")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class KhieuNai {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaKN")
    private Integer maKN;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "MaChuyen", nullable = false)
    private Chuyen chuyen;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "NguoiGui", nullable = false)
    private TaiKhoan nguoiGui;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "MaLoaiKN", nullable = false)
    private LoaiKhieuNai loaiKhieuNai;

    @Column(name = "NoiDung", nullable = false, length = 1000)
    private String noiDung;

    @Column(name = "DeNghi", length = 500)
    private String deNghi;

    @Builder.Default
    @Column(name = "ThoiGianGui", nullable = false)
    private LocalDateTime thoiGianGui = LocalDateTime.now();

    @Column(name = "KetQua", length = 30)
    private String ketQua;

    @Column(name = "SoTienHoan", precision = 18, scale = 2)
    private BigDecimal soTienHoan;

    @Column(name = "GhiChuXL", length = 500)
    private String ghiChuXL;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "NguoiXL")
    private TaiKhoan nguoiXL;

    @Column(name = "ThoiGianXL")
    private LocalDateTime thoiGianXL;
}
