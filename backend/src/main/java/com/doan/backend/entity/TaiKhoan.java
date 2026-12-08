package com.doan.backend.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "TAIKHOAN")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TaiKhoan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaTK")
    private Integer maTK;

    @ManyToOne
    @JoinColumn(name = "MaNhom", nullable = false)
    private NhomNguoiDung nhomNguoiDung;

    @Column(name = "HoTen", nullable = false, length = 100)
    private String hoTen;

    @Column(name = "SDT", nullable = false, unique = true, length = 10)
    private String sdt;

    @Column(name = "Email", nullable = false, unique = true, length = 100)
    private String email;

    @Column(name = "MatKhauHash", nullable = false)
    private String matKhauHash;

    @Column(name = "Avatar")
    private String avatar;

    @Column(name = "DiaChi")
    private String diaChi;

    @Builder.Default
    @Column(name = "TrangThai", nullable = false, length = 20)
    private String trangThai = "Hoạt động";

    @Column(name = "LyDoKhoa")
    private String lyDoKhoa;

    @Builder.Default
    @Column(name = "NgayTao", nullable = false)
    private LocalDateTime ngayTao = LocalDateTime.now();
}
