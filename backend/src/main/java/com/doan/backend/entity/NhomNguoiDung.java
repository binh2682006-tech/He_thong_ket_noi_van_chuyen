package com.doan.backend.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "NHOMNGUOIDUNG")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class NhomNguoiDung {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaNhom")
    private Integer maNhom;

    @Column(name = "TenNhom", nullable = false, unique = true, length = 50)
    private String tenNhom;

    @Column(name = "MoTa", length = 200)
    private String moTa;
}
