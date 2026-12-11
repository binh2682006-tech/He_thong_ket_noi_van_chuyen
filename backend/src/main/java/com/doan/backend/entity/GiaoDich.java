package com.doan.backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "GIAODICH")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GiaoDich {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaGD")
    private Integer maGD;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "MaChuyen", nullable = false)
    private Chuyen chuyen;

    @Column(name = "MaGDCong", nullable = false, unique = true, length = 80)
    private String maGDCong;

    @Column(name = "SoTien", nullable = false, precision = 18, scale = 2)
    private BigDecimal soTien;

    @Column(name = "PhuongThuc", nullable = false, length = 30)
    private String phuongThuc;

    @Column(name = "TrangThai", nullable = false, length = 30)
    private String trangThai;

    @Builder.Default
    @Column(name = "ThoiGian", nullable = false)
    private LocalDateTime thoiGian = LocalDateTime.now();

    @Column(name = "HoaHong", precision = 18, scale = 2)
    private BigDecimal hoaHong;

    @Column(name = "TienGiaiNgan", precision = 18, scale = 2)
    private BigDecimal tienGiaiNgan;
}
