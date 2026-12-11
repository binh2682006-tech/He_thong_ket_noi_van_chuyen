package com.doan.backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "BAOGIA")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BaoGia {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaBG")
    private Integer maBG;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "MaBD", nullable = false)
    private BaiDang baiDang;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "MaTX", nullable = false)
    private TaiXe taiXe;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "BienSo", nullable = false)
    private Xe xe;

    @Column(name = "GiaBao", nullable = false, precision = 18, scale = 2)
    private BigDecimal giaBao;

    @Column(name = "TGLayDuKien", nullable = false)
    private LocalDateTime tgLayDuKien;

    @Column(name = "TGGiaoDuKien", nullable = false)
    private LocalDateTime tgGiaoDuKien;

    @Column(name = "HieuLucDen", nullable = false)
    private LocalDateTime hieuLucDen;

    @Column(name = "GhiChu", length = 500)
    private String ghiChu;

    @Builder.Default
    @Column(name = "TrangThai", nullable = false, length = 30)
    private String trangThai = "Còn hiệu lực";
}
