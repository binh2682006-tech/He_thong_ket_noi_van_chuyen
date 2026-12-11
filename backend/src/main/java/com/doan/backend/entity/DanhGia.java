package com.doan.backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "DANHGIA", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"MaChuyen", "NguoiDanhGia"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DanhGia {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaDG")
    private Integer maDG;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaChuyen", nullable = false)
    private Chuyen chuyen;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "NguoiDanhGia", nullable = false)
    private TaiKhoan nguoiDanhGia;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "NguoiDuocDG", nullable = false)
    private TaiKhoan nguoiDuocDG;

    @Column(name = "SoSao", nullable = false)
    private Integer soSao;

    @Column(name = "NhanXet", length = 500)
    private String nhanXet;

    @Builder.Default
    @Column(name = "ThoiGian", nullable = false)
    private LocalDateTime thoiGian = LocalDateTime.now();
}
