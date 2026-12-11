package com.doan.backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "VITRI")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ViTri {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaVT")
    private Integer maVT;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaChuyen", nullable = false)
    private Chuyen chuyen;

    @Column(name = "KinhDo", nullable = false)
    private Double kinhDo;

    @Column(name = "ViDo", nullable = false)
    private Double viDo;

    @Builder.Default
    @Column(name = "ThoiGian", nullable = false)
    private LocalDateTime thoiGian = LocalDateTime.now();
}
