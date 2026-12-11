package com.doan.backend.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "LOAIHANG")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoaiHang {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaLoaiHang")
    private Integer maLoaiHang;

    @Column(name = "TenLoaiHang", nullable = false, unique = true, length = 100)
    private String tenLoaiHang;

    @Column(name = "LaHangCam", nullable = false)
    private Boolean laHangCam = false;
}