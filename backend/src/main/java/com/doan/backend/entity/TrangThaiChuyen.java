package com.doan.backend.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "TRANGTHAI_CHUYEN")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TrangThaiChuyen {

    @Id
    @Column(name = "MaTT")
    private Integer maTT;

    @Column(name = "TenTT", nullable = false, unique = true, length = 50)
    private String tenTT;

    @Column(name = "ThuTu", nullable = false, unique = true)
    private Integer thuTu;
}