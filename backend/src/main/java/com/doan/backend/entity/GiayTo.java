package com.doan.backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "GIAYTO")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GiayTo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaGT")
    private Integer maGT;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaTX", nullable = false)
    private TaiXe taiXe;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "BienSo")
    private Xe xe;

    @Column(name = "LoaiGT", nullable = false, length = 50)
    private String loaiGT;

    @Column(name = "DuongDan", nullable = false, length = 300)
    private String duongDan;

    @Builder.Default
    @Column(name = "TrangThai", length = 30, columnDefinition = "VARCHAR(30) DEFAULT 'Chờ duyệt'")
    private String trangThai = "Chờ duyệt";

    @Builder.Default
    @Column(name = "NgayTaiLen")
    private LocalDateTime ngayTaiLen = LocalDateTime.now();
}
