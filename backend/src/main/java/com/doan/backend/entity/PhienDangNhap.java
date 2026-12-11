package com.doan.backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "PHIENDANGNHAP")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PhienDangNhap {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaPhien")
    private Integer maPhien;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "MaTK", nullable = false)
    private TaiKhoan taiKhoan;

    @Column(name = "Token", nullable = false, unique = true, length = 100)
    private String token;

    @Column(name = "HetHanLuc", nullable = false)
    private LocalDateTime hetHanLuc;
}
