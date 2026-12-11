package com.doan.backend.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "LOAIXE")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoaiXe {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaLoaiXe")
    private Integer maLoaiXe;

    @Column(name = "TenLoaiXe", nullable = false, unique = true, length = 100)
    private String tenLoaiXe;

    @ManyToOne
    @JoinColumn(name = "MaHangYeuCau", nullable = false)
    private HangGplx hangYeuCau;

}