package com.doan.backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "BAIDANG")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BaiDang {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaBD")
    private Integer maBD;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "MaKH", nullable = false)
    private TaiKhoan khachHang;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "MaLoaiHang", nullable = false)
    private LoaiHang loaiHang;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "MaLoaiXe", nullable = false)
    private LoaiXe loaiXe;

    @Column(name = "TieuDe", nullable = false, length = 200)
    private String tieuDe;

    @Column(name = "DiemLay", nullable = false, length = 255)
    private String diemLay;

    @Column(name = "DiemGiao", nullable = false, length = 255)
    private String diemGiao;

    @Column(name = "ToaDoLay", length = 60)
    private String toaDoLay;

    @Column(name = "ToaDoGiao", length = 60)
    private String toaDoGiao;

    @Column(name = "KhoiLuongKg", nullable = false, precision = 10, scale = 2)
    private BigDecimal khoiLuongKg;

    @Column(name = "KichThuoc", length = 100)
    private String kichThuoc;

    @Column(name = "ThoiGianLay", nullable = false)
    private LocalDateTime thoiGianLay;

    @Column(name = "GiaMongMuon", precision = 18, scale = 2)
    private BigDecimal giaMongMuon;

    @Builder.Default
    @Column(name = "GiaoNhanh", nullable = false)
    private Boolean giaoNhanh = false;

    @Builder.Default
    @Column(name = "PhiDichVuThem", nullable = false, precision = 18, scale = 2)
    private BigDecimal phiDichVuThem = BigDecimal.ZERO;

    @Column(name = "NguoiNhan", nullable = false, length = 100)
    private String nguoiNhan;

    @Column(name = "SDTNguoiNhan", nullable = false, length = 10)
    private String sdtNguoiNhan;

    @Column(name = "GhiChu", length = 500)
    private String ghiChu;

    @Builder.Default
    @Column(name = "TrangThai", nullable = false, length = 30)
    private String trangThai = "Đã duyệt";

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "NguoiDuyet")
    private TaiKhoan nguoiDuyet;

    @Column(name = "LyDoTuChoi", length = 500)
    private String lyDoTuChoi;

    @Builder.Default
    @Column(name = "NgayDang", nullable = false)
    private LocalDateTime ngayDang = LocalDateTime.now();

    @Builder.Default
    @Column(name = "DaGoiYTangGia", nullable = false, columnDefinition = "BIT(1) DEFAULT 0")
    private Boolean daGoiYTangGia = false;

    @Column(name = "ThoiGianGoiYTangGia")
    private LocalDateTime thoiGianGoiYTangGia;

    @Column(name = "ThoiGianDayDon")
    private LocalDateTime thoiGianDayDon;

    @Builder.Default
    @Column(name = "SoLanTangGia", nullable = false, columnDefinition = "INT DEFAULT 0")
    private Integer soLanTangGia = 0;
}
