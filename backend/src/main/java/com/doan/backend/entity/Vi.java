package com.doan.backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "VI")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Vi {
    @Id
    @Column(name = "MaTK")
    private Integer maTK;

    @OneToOne(fetch = FetchType.EAGER)
    @MapsId
    @JoinColumn(name = "MaTK")
    private TaiKhoan taiKhoan;

    @Builder.Default
    @Column(name = "SoDu", nullable = false, precision = 18, scale = 2)
    private BigDecimal soDu = BigDecimal.ZERO;
}
