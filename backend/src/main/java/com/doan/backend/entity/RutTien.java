package com.doan.backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "RUTTIEN")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RutTien {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaRT")
    private Integer maRT;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "MaTK", nullable = false)
    private Vi vi;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "MaNH", nullable = false)
    private NganHang nganHang;

    @Column(name = "SoTaiKhoan", nullable = false, length = 50)
    private String soTaiKhoan;

    @Column(name = "TenChuTK", nullable = false, length = 100)
    private String tenChuTK;

    @Column(name = "SoTien", nullable = false, precision = 18, scale = 2)
    private BigDecimal soTien;

    @Builder.Default
    @Column(name = "TrangThai", nullable = false, length = 30)
    private String trangThai = "Chờ xử lý";

    @Builder.Default
    @Column(name = "ThoiGianYC", nullable = false)
    private LocalDateTime thoiGianYC = LocalDateTime.now();
}
