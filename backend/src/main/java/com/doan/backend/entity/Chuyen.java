package com.doan.backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "CHUYEN")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Chuyen {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaChuyen")
    private Integer maChuyen;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "MaBG", nullable = false, unique = true)
    private BaoGia baoGia;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "MaTT", nullable = false)
    private TrangThaiChuyen trangThaiChuyen;

    @Column(name = "ThoiGianBatDau")
    private LocalDateTime thoiGianBatDau;

    @Column(name = "TGGiaoThucTe")
    private LocalDateTime tgGiaoThucTe;

    @Column(name = "TinhTrangHang", length = 30)
    private String tinhTrangHang;

    @Column(name = "MoTaSuCo", length = 500)
    private String moTaSuCo;

    @Builder.Default
    @Column(name = "KhachDaNhan", nullable = false)
    private Boolean khachDaNhan = false;

    @Column(name = "TGXacNhanNhan")
    private LocalDateTime tgXacNhanNhan;
}
