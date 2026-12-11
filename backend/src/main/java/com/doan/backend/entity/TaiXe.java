package com.doan.backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "TAIXE")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TaiXe {
    @Id
    @Column(name = "MaTX")
    private Integer maTX;

    @OneToOne(fetch = FetchType.EAGER)
    @MapsId
    @JoinColumn(name = "MaTX")
    private TaiKhoan taiKhoan;

    @Column(name = "NgaySinh", nullable = false)
    private LocalDate ngaySinh;

    @Column(name = "CCCD", nullable = false, unique = true, length = 12)
    private String cccd;

    @Column(name = "SoGPLX", nullable = false, unique = true, length = 30)
    private String soGPLX;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "MaHang", nullable = false)
    private HangGplx hangGplx;

    @Column(name = "NgayHetHanGPLX", nullable = false)
    private LocalDate ngayHetHanGPLX;

    @Builder.Default
    @Column(name = "TrangThaiDuyet", nullable = false, length = 30)
    private String trangThaiDuyet = "Chờ duyệt";

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "NguoiDuyet")
    private TaiKhoan nguoiDuyet;

    @Column(name = "NgayDuyet")
    private LocalDateTime ngayDuyet;

    @Column(name = "LyDoTuChoi", length = 500)
    private String lyDoTuChoi;
}
