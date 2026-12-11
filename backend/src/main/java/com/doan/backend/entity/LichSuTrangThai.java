package com.doan.backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "LICHSU_TRANGTHAI")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LichSuTrangThai {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaLS")
    private Integer maLS;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaChuyen", nullable = false)
    private Chuyen chuyen;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "MaTT", nullable = false)
    private TrangThaiChuyen trangThaiChuyen;

    @Builder.Default
    @Column(name = "ThoiGian", nullable = false)
    private LocalDateTime thoiGian = LocalDateTime.now();
}
