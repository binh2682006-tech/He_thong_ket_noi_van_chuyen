package com.doan.backend.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "PHANQUYEN")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PhanQuyen {
    @EmbeddedId
    private PhanQuyenId id;

    @ManyToOne(fetch = FetchType.EAGER)
    @MapsId("maNhom")
    @JoinColumn(name = "MaNhom", nullable = false)
    private NhomNguoiDung nhomNguoiDung;

    @ManyToOne(fetch = FetchType.EAGER)
    @MapsId("maCN")
    @JoinColumn(name = "MaCN", nullable = false)
    private ChucNang chucNang;

    @Builder.Default
    @Column(name = "Xem", nullable = false)
    private Boolean xem = false;

    @Builder.Default
    @Column(name = "Them", nullable = false)
    private Boolean them = false;

    @Builder.Default
    @Column(name = "Sua", nullable = false)
    private Boolean sua = false;

    @Builder.Default
    @Column(name = "Xoa", nullable = false)
    private Boolean xoa = false;
}
