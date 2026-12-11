package com.doan.backend.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "LOAIKHIEUNAI")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoaiKhieuNai {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaLoaiKN")
    private Integer maLoaiKN;

    @Column(name = "TenLoaiKN", nullable = false, unique = true, length = 100)
    private String tenLoaiKN;
}