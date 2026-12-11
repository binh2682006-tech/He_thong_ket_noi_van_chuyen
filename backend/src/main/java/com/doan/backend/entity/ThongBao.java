package com.doan.backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "THONGBAO")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ThongBao {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaTB")
    private Integer maTB;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaTK", nullable = false)
    private TaiKhoan taiKhoan;

    @Column(name = "LoaiSuKien", nullable = false, length = 50)
    private String loaiSuKien;

    @Builder.Default
    @Column(name = "Kenh", nullable = false, length = 30)
    private String kenh = "Ứng dụng";

    @Column(name = "NoiDung", nullable = false, length = 500)
    private String noiDung;

    @Builder.Default
    @Column(name = "DaDoc", nullable = false)
    private Boolean daDoc = false;

    @Builder.Default
    @Column(name = "ThoiGian", nullable = false)
    private LocalDateTime thoiGian = LocalDateTime.now();
}
