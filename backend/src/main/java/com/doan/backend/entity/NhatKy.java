package com.doan.backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "NHATKY")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NhatKy {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaNK")
    private Integer maNK;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "MaTK")
    private TaiKhoan taiKhoan;

    @Column(name = "HanhDong", nullable = false, length = 80)
    private String hanhDong;

    @Column(name = "DoiTuong", nullable = false, length = 80)
    private String doiTuong;

    @Column(name = "MaDoiTuong", length = 50)
    private String maDoiTuong;

    @Column(name = "ChiTiet", length = 1000)
    private String chiTiet;

    @Builder.Default
    @Column(name = "ThoiGian", nullable = false)
    private LocalDateTime thoiGian = LocalDateTime.now();
}
