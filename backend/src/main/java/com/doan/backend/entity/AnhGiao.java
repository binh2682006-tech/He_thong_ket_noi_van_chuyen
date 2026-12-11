package com.doan.backend.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "ANH_GIAO")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AnhGiao {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaAnh")
    private Integer maAnh;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaChuyen", nullable = false)
    private Chuyen chuyen;

    @Column(name = "DuongDan", nullable = false, length = 300)
    private String duongDan;
}
