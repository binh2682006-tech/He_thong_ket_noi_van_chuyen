package com.doan.backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "GIAODICH_VI")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GiaoDichVi {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaGDV")
    private Integer maGDV;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaTK", nullable = false)
    private Vi vi;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaChuyen")
    private Chuyen chuyen;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "MaLoaiGD", nullable = false)
    private LoaiGdVi loaiGdVi;

    @Column(name = "SoTien", nullable = false, precision = 18, scale = 2)
    private BigDecimal soTien;

    @Column(name = "SoDuSau", nullable = false, precision = 18, scale = 2)
    private BigDecimal soDuSau;

    @Column(name = "NoiDung", length = 500)
    private String noiDung;

    @Builder.Default
    @Column(name = "ThoiGian", nullable = false)
    private LocalDateTime thoiGian = LocalDateTime.now();
}
