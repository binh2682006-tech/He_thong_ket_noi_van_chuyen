package com.doan.backend.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "BANGCHUNG_KN")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BangChungKn {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaBC")
    private Integer maBC;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaKN", nullable = false)
    private KhieuNai khieuNai;

    @Column(name = "DuongDan", nullable = false, length = 300)
    private String duongDan;
}
