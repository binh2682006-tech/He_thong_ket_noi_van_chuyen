package com.doan.backend.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "LOAIGDVI")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoaiGdVi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaLoaiGD")
    private Integer maLoaiGD;

    @Column(name = "TenLoaiGD", nullable = false, unique = true, length = 100)
    private String tenLoaiGD;

    @Column(name = "Dau", nullable = false)
    private Integer dau; // +1 (cộng tiền) hoặc -1 (trừ tiền)
}