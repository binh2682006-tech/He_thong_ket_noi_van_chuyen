package com.doan.backend.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "NGANHANG")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class NganHang {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaNH")
    private Integer maNH;

    @Column(name = "TenNH", nullable = false, unique = true, length = 100)
    private String tenNH;
}