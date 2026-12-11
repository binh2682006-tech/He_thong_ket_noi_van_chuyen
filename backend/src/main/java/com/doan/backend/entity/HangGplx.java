package com.doan.backend.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "HANGGPLX")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class HangGplx {

    @Id
    @Column(name = "MaHang", length = 10)
    private String maHang;

    @Column(name = "TenHang", nullable = false, unique = true, length = 100)
    private String tenhang;
}
