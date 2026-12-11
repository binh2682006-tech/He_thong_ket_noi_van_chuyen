package com.doan.backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "HUYCHUYEN")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HuyChuyen {
    @Id
    @Column(name = "MaChuyen")
    private Integer maChuyen;

    @OneToOne(fetch = FetchType.EAGER)
    @MapsId
    @JoinColumn(name = "MaChuyen")
    private Chuyen chuyen;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "NguoiHuy", nullable = false)
    private TaiKhoan nguoiHuy;

    @Column(name = "LyDo", nullable = false, length = 500)
    private String lyDo;

    @Builder.Default
    @Column(name = "ThoiGianHuy", nullable = false)
    private LocalDateTime thoiGianHuy = LocalDateTime.now();

    @Builder.Default
    @Column(name = "PhiHuy", nullable = false, precision = 18, scale = 2)
    private BigDecimal phiHuy = BigDecimal.ZERO;
}
