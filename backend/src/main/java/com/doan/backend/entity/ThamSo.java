package com.doan.backend.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "THAMSO")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ThamSo {

    @Id
    @Column(name = "MaTS", length = 10)
    private String maTS;

    @Column(name = "GiaTri", nullable = false, precision = 18, scale = 2)
    private BigDecimal giaTri;

    @Column(name = "GhiChu", length = 255)
    private String ghiChu;
}