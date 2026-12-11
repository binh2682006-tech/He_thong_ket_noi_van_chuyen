package com.doan.backend.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "ANH_BAIDANG")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AnhBaiDang {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaAnh")
    private Integer maAnh;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaBD", nullable = false)
    private BaiDang baiDang;

    @Column(name = "DuongDan", nullable = false, length = 300)
    private String duongDan;
}
