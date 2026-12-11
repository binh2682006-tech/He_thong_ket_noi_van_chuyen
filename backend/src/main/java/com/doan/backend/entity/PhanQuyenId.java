package com.doan.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;

import java.io.Serializable;

@Embeddable
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PhanQuyenId implements Serializable {
    @Column(name = "MaNhom")
    private Integer maNhom;

    @Column(name = "MaCN")
    private Integer maCN;
}
