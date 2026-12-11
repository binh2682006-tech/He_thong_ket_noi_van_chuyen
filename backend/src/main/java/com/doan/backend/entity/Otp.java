package com.doan.backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "OTP")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Otp {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaOTP")
    private Integer maOTP;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaTK", nullable = false)
    private TaiKhoan taiKhoan;

    @Column(name = "MaXacThuc", nullable = false, length = 6)
    private String maXacThuc;

    @Column(name = "MucDich", nullable = false, length = 30)
    private String mucDich;

    @Column(name = "HetHanLuc", nullable = false)
    private LocalDateTime hetHanLuc;

    @Builder.Default
    @Column(name = "SoLanSai", nullable = false)
    private Integer soLanSai = 0;
}
