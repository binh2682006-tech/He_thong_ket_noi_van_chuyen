package com.doan.backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "TINNHAN")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TinNhan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaTN")
    private Integer maTN;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "MaBD", nullable = false)
    private BaiDang baiDang;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "MaBG")
    private BaoGia baoGia;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "MaNguoiGui", nullable = false)
    private TaiKhoan nguoiGui;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "MaNguoiNhan", nullable = false)
    private TaiKhoan nguoiNhan;

    @Column(name = "NoiDung", nullable = false, length = 1000)
    private String noiDung;

    @Builder.Default
    @Column(name = "ThoiGian", nullable = false)
    private LocalDateTime thoiGian = LocalDateTime.now();

    @Builder.Default
    @Column(name = "DaDoc", nullable = false, columnDefinition = "BIT(1) DEFAULT 0")
    private Boolean daDoc = false;

    @Builder.Default
    @Column(name = "LoaiTinNhan", nullable = false, length = 30, columnDefinition = "VARCHAR(30) DEFAULT 'TEXT'")
    private String loaiTinNhan = "TEXT"; // 'TEXT' | 'PRICE_OFFER' | 'PRICE_ACCEPTED' | 'PRICE_REJECTED'

    @Column(name = "GiaDeXuat", precision = 18, scale = 2)
    private BigDecimal giaDeXuat;

    @Column(name = "TrangThaiDeXuat", length = 30)
    private String trangThaiDeXuat; // 'Đang chờ' | 'Đã chấp nhận' | 'Đã từ chối' | 'Đã thay thế' | null
}
