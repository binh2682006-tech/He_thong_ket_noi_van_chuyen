package com.doan.backend.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "CHUCNANG")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChucNang {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaCN")
    private Integer maCN;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "MaNhomCN", nullable = false)
    private NhomChucNang nhomChucNang;

    @Column(name = "TenCN", nullable = false, length = 100)
    private String tenCN;

    @Column(name = "Url", nullable = false, unique = true, length = 150)
    private String url;

    @Builder.Default
    @Column(name = "HienThiMenu", nullable = false)
    private Boolean hienThiMenu = true;

    @Builder.Default
    @Column(name = "ThuTu", nullable = false)
    private Integer thuTu = 1;
}
