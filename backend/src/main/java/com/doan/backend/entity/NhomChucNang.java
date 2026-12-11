package com.doan.backend.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "NHOMCHUCNANG")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NhomChucNang {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaNhomCN")
    private Integer maNhomCN;

    @Column(name = "TenNhomCN", nullable = false, unique = true, length = 100)
    private String tenNhomCN;
}
